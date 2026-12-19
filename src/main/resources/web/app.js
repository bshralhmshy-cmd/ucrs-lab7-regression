(() => {
    "use strict";

    const state = {
        studentId: null,
        student: null,
        courses: []
    };

    const byId = (id) => document.getElementById(id);

    function setMessage(element, text, type) {
        element.textContent = text || "";
        element.classList.remove("success", "error");
        if (text && type) element.classList.add(type);
    }

    async function api(path, options = {}) {
        const response = await fetch(path, {
            headers: { "Content-Type": "application/json", ...(options.headers || {}) },
            ...options
        });

        let data = {};
        const text = await response.text();
        if (text) {
            try { data = JSON.parse(text); }
            catch { data = { message: text }; }
        }

        if (!response.ok) {
            const error = new Error(data.message || `Request failed (${response.status})`);
            error.status = response.status;
            error.data = data;
            throw error;
        }
        return data;
    }

    function showPanel(panelId) {
        ["dashboardPanel", "coursesPanel", "registrationPanel"].forEach((id) => {
            byId(id).classList.toggle("hidden", id !== panelId);
        });
    }

    function showLogin() {
        state.studentId = null;
        state.student = null;
        state.courses = [];
        byId("appView").classList.add("hidden");
        byId("loginView").classList.remove("hidden");
        byId("loginForm").reset();
        setMessage(byId("loginMessage"), "", null);
        document.title = "UCRS Login";
        byId("studentId").focus();
    }

    async function refreshStudent() {
        if (!state.studentId) return;
        state.student = await api(`/api/students/${encodeURIComponent(state.studentId)}`);
        renderStudent();
    }

    async function refreshCourses() {
        state.courses = await api("/api/courses");
        renderCourses();
    }

    function renderStudent() {
        const student = state.student;
        byId("welcomeMessage").textContent = `Welcome ${student.id}`;
        byId("creditValue").textContent = String(student.registeredCreditHours);
        byId("dashboardStudentId").textContent = student.id;
        byId("dashboardCredits").textContent = String(student.registeredCreditHours);
        byId("dashboardCourseCount").textContent = String(student.registeredCourses.length);
        byId("dashboardWaitlistCount").textContent = String((student.waitlistedCourses || []).length);
        renderRegistration();
        renderWaitlist();
    }

    function renderCourses() {
        const body = byId("courseTableBody");
        body.replaceChildren();

        for (const course of state.courses) {
            const row = document.createElement("tr");
            row.id = `courseRow-${course.code}`;

            const values = [
                course.code,
                course.name,
                String(course.creditHours),
                course.prerequisite || "None"
            ];
            for (const value of values) {
                const cell = document.createElement("td");
                cell.textContent = value;
                row.appendChild(cell);
            }

            const seatsCell = document.createElement("td");
            const seats = document.createElement("span");
            seats.id = `seats-${course.code}`;
            seats.className = "status-pill";
            seats.textContent = String(course.availableSeats);
            seatsCell.appendChild(seats);
            row.appendChild(seatsCell);

            const actionCell = document.createElement("td");
            const button = document.createElement("button");
            button.type = "button";
            button.className = "table-button";
            if (course.availableSeats <= 0) {
                button.id = `waitlist-${course.code}`;
                button.textContent = "Join Waitlist";
                button.addEventListener("click", () => waitlistCourse(course.code));
            } else {
                button.id = `register-${course.code}`;
                button.textContent = "Register";
                button.addEventListener("click", () => registerCourse(course.code));
            }
            actionCell.appendChild(button);
            row.appendChild(actionCell);

            body.appendChild(row);
        }
    }

    function renderRegistration() {
        if (!state.student) return;
        const registered = state.student.registeredCourses || [];
        const empty = byId("registrationEmpty");
        const table = byId("registrationTable");
        const body = byId("registrationTableBody");
        body.replaceChildren();

        if (registered.length === 0) {
            empty.classList.remove("hidden");
            table.classList.add("hidden");
            return;
        }

        empty.classList.add("hidden");
        table.classList.remove("hidden");

        for (const code of registered) {
            const course = state.courses.find((item) => item.code === code);
            const row = document.createElement("tr");

            const codeCell = document.createElement("td");
            codeCell.textContent = code;
            row.appendChild(codeCell);

            const nameCell = document.createElement("td");
            nameCell.textContent = course ? course.name : "—";
            row.appendChild(nameCell);

            const creditsCell = document.createElement("td");
            creditsCell.textContent = course ? String(course.creditHours) : "—";
            row.appendChild(creditsCell);

            const actionCell = document.createElement("td");
            const button = document.createElement("button");
            button.type = "button";
            button.id = `drop-${code}`;
            button.className = "table-button drop";
            button.textContent = "Drop";
            button.addEventListener("click", () => dropCourse(code));
            actionCell.appendChild(button);
            row.appendChild(actionCell);

            body.appendChild(row);
        }
    }


    function renderWaitlist() {
        if (!state.student) return;
        const waitlisted = state.student.waitlistedCourses || [];
        const empty = byId("waitlistEmpty");
        const table = byId("waitlistTable");
        const body = byId("waitlistTableBody");
        body.replaceChildren();

        if (waitlisted.length === 0) {
            empty.classList.remove("hidden");
            table.classList.add("hidden");
            return;
        }
        empty.classList.add("hidden");
        table.classList.remove("hidden");
        for (const code of waitlisted) {
            const course = state.courses.find((item) => item.code === code);
            const row = document.createElement("tr");
            const values = [code, course ? course.name : "—", course ? String(course.creditHours) : "—", course ? String(course.availableSeats) : "—"];
            for (const value of values) {
                const cell = document.createElement("td");
                cell.textContent = value;
                row.appendChild(cell);
            }
            body.appendChild(row);
        }
    }

    async function registerCourse(code) {
        setMessage(byId("registrationMessage"), "", null);
        try {
            const result = await api(`/api/students/${encodeURIComponent(state.studentId)}/register/${encodeURIComponent(code)}`, {
                method: "POST"
            });
            setMessage(byId("registrationMessage"), result.message, "success");
            await Promise.all([refreshStudent(), refreshCourses()]);
        } catch (error) {
            setMessage(byId("registrationMessage"), error.message, "error");
            await Promise.all([refreshStudent(), refreshCourses()]);
        }
    }


    async function waitlistCourse(code) {
        setMessage(byId("registrationMessage"), "", null);
        try {
            const result = await api(`/api/students/${encodeURIComponent(state.studentId)}/waitlist/${encodeURIComponent(code)}`, { method: "POST" });
            setMessage(byId("registrationMessage"), result.message, "success");
            await Promise.all([refreshStudent(), refreshCourses()]);
        } catch (error) {
            setMessage(byId("registrationMessage"), error.message, "error");
            await Promise.all([refreshStudent(), refreshCourses()]);
        }
    }

    async function dropCourse(code) {
        setMessage(byId("dropMessage"), "", null);
        try {
            const result = await api(`/api/students/${encodeURIComponent(state.studentId)}/courses/${encodeURIComponent(code)}`, {
                method: "DELETE"
            });
            setMessage(byId("dropMessage"), result.message, "success");
            await Promise.all([refreshStudent(), refreshCourses()]);
        } catch (error) {
            setMessage(byId("dropMessage"), error.message, "error");
            await Promise.all([refreshStudent(), refreshCourses()]);
        }
    }

    byId("loginForm").addEventListener("submit", async (event) => {
        event.preventDefault();
        const studentId = byId("studentId").value.trim();
        const password = byId("password").value;
        setMessage(byId("loginMessage"), "", null);

        try {
            const result = await api("/api/login", {
                method: "POST",
                body: JSON.stringify({ studentId, password })
            });

            state.studentId = result.student.id;
            state.student = result.student;
            await refreshCourses();
            renderStudent();

            byId("loginView").classList.add("hidden");
            byId("appView").classList.remove("hidden");
            showPanel("dashboardPanel");
            document.title = "UCRS Dashboard";
            setMessage(byId("globalMessage"), "Login successful.", "success");
        } catch (error) {
            setMessage(byId("loginMessage"), error.message || "Invalid credentials.", "error");
        }
    });

    byId("dashboardButton").addEventListener("click", async () => {
        await refreshStudent();
        showPanel("dashboardPanel");
    });

    byId("viewCoursesButton").addEventListener("click", async () => {
        await Promise.all([refreshStudent(), refreshCourses()]);
        setMessage(byId("registrationMessage"), "", null);
        showPanel("coursesPanel");
    });

    byId("myRegistrationButton").addEventListener("click", async () => {
        await Promise.all([refreshStudent(), refreshCourses()]);
        setMessage(byId("dropMessage"), "", null);
        renderRegistration();
        renderWaitlist();
        showPanel("registrationPanel");
    });

    byId("refreshCoursesButton").addEventListener("click", async () => {
        await Promise.all([refreshStudent(), refreshCourses()]);
    });

    byId("logoutButton").addEventListener("click", showLogin);

    showLogin();
})();

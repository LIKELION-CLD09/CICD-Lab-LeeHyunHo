// 로그인
const loginForm = document.getElementById("loginForm");

if (loginForm) {
    loginForm.addEventListener("submit", async function (event) {

        event.preventDefault();

        const username = document.getElementById("username").value;
        const password = document.getElementById("password").value;
        const message = document.getElementById("message");

        message.textContent = "";

        try {
            const response = await fetch("/api/auth/login", {
                method: "POST",
                credentials: "same-origin",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    username: username,
                    password: password
                })
            });

            if (!response.ok) {
                const error = await response.json();
                message.textContent = error.message;
                return;
            }

            const csrfToken = response.headers.get("X-CSRF-TOKEN");
            const role = response.headers.get("X-USER-ROLE");

            if (!csrfToken || !role) {
                message.textContent = "인증 정보를 확인할 수 없습니다.";
                return;
            }

            sessionStorage.setItem("csrfToken", csrfToken);
            sessionStorage.setItem("username", username);
            sessionStorage.setItem("role", role);

            if (role === "ROLE_ADMIN") {
                window.location.href = "/admin.html";
            } else if (role === "ROLE_USER") {
                window.location.href = "/user.html";
            } else {
                message.textContent = "사용자 권한이 올바르지 않습니다.";
            }

        } catch (error) {
            message.textContent = "서버 연결 중 오류가 발생했습니다.";
        }
    });
}


// 회원가입
const signupForm = document.getElementById("signupForm");

if (signupForm) {
    signupForm.addEventListener("submit", async function (event) {

        event.preventDefault();

        const username = document.getElementById("username").value;
        const password = document.getElementById("password").value;
        const passwordConfirm = document.getElementById("passwordConfirm").value;
        const name = document.getElementById("name").value;
        const department = document.getElementById("department").value;
        const message = document.getElementById("message");

        message.textContent = "";

        if (password !== passwordConfirm) {
            message.textContent = "비밀번호가 일치하지 않습니다.";
            return;
        }

        try {
            const response = await fetch("/api/auth/signup", {
                method: "POST",
                credentials: "same-origin",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    username: username,
                    password: password,
                    name: name,
                    department: department
                })
            });

            if (!response.ok) {
                const error = await response.json();
                message.textContent = error.message;
                return;
            }

            alert("회원가입이 완료되었습니다.");

            window.location.href = "/index.html";

        } catch (error) {
            message.textContent = "서버 연결 중 오류가 발생했습니다.";
        }
    });
}
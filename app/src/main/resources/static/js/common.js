// 공통 API 요청
async function apiRequest(url, method = "GET", data = null) {

    const headers = {
        "Content-Type": "application/json"
    };

    const csrfToken = sessionStorage.getItem("csrfToken");

    if (method !== "GET") {

        if (!csrfToken) {
            window.location.href = "/index.html";
            throw new Error("다시 로그인해주세요.");
        }

        headers["X-CSRF-TOKEN"] = csrfToken;
    }

    const options = {
        method: method,
        credentials: "same-origin",
        headers: headers
    };

    if (data !== null) {
        options.body = JSON.stringify(data);
    }

    const response = await fetch(url, options);

    if (response.status === 401) {

        sessionStorage.clear();

        window.location.href = "/index.html";

        throw new Error("로그인이 필요합니다.");
    }

    if (!response.ok) {
        const error = await response.json();
        throw new Error(error.message || "요청 처리에 실패했습니다.");
    }

    const text = await response.text();

    if (text) {
        return JSON.parse(text);
    }

    return null;
}


// 로그인 사용자 정보 표시
function showUserInfo() {

    const username = sessionStorage.getItem("username");
    const role = sessionStorage.getItem("role");

    if (!username || !role || !sessionStorage.getItem("csrfToken")) {
        window.location.href = "/index.html";
        return false;
    }

    const roleName = role === "ROLE_ADMIN" ? "관리자" : "일반 직원";

    document.getElementById("userInfo").textContent =
        username + "님 (" + roleName + ")";

    return true;
}


// 로그아웃
async function logout() {

    try {
        await apiRequest("/api/auth/logout", "POST");

        sessionStorage.clear();

        window.location.href = "/index.html";

    } catch (error) {
        alert(error.message);
    }
}


// 테이블 셀 추가
function addCell(row, value) {

    const cell = row.insertCell();

    cell.textContent = value ?? "-";

    return cell;
}


// 자원 유형 표시
function resourceTypeName(type) {

    if (type === "ROOM") {
        return "회의실";
    }

    if (type === "EQUIPMENT") {
        return "공용 장비";
    }

    return type;
}


// 자원 상태 표시
function resourceStatusName(status) {

    if (status === "AVAILABLE") {
        return "사용 가능";
    }

    if (status === "MAINTENANCE") {
        return "점검 중";
    }

    if (status === "UNAVAILABLE") {
        return "사용 불가";
    }

    return status;
}


// 예약 상태 표시
function reservationStatusName(status) {

    switch (status) {

        case "PENDING":
            return "승인 대기";

        case "APPROVED":
            return "예약 승인";

        case "REJECTED":
            return "예약 반려";

        case "CANCELLED":
            return "예약 취소";

        case "COMPLETED":
            return "반납 완료";

        case "NO_SHOW":
            return "노쇼";

        default:
            return status;
    }
}


// 날짜 및 시간 표시
function formatDateTime(value) {

    if (!value) {
        return "-";
    }

    return value.replace("T", " ");
}
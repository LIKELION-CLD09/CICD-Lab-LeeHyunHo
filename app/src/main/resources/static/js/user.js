let currentPage = 0;
let reservationCurrentPage = 0;

const pageSize = 10;


// 자원 목록 조회 및 조건 검색
async function loadResources(page = 0) {

    const params = new URLSearchParams();

    const type = document.getElementById("searchType").value;
    const status = document.getElementById("searchStatus").value;
    const name = document.getElementById("searchName").value;
    const location = document.getElementById("searchLocation").value;
    const capacity = document.getElementById("searchCapacity").value;

    if (type) params.set("type", type);
    if (status) params.set("status", status);
    if (name) params.set("name", name);
    if (location) params.set("location", location);
    if (capacity) params.set("minCapacity", capacity);

    params.set("page", page);
    params.set("size", pageSize);

    try {
        const result = await apiRequest("/api/resources?" + params);

        const resourceList = document.getElementById("resourceList");

        resourceList.replaceChildren();

        for (const resource of result.content) {

            const row = resourceList.insertRow();

            addCell(row, resource.id);
            addCell(row, resource.name);
            addCell(row, resourceTypeName(resource.type));
            addCell(row, resource.location);
            addCell(row, resourceStatusName(resource.status));

            const action = row.insertCell();

            // 상세 조회 버튼
            const detailButton = document.createElement("button");

            detailButton.textContent = "상세";

            detailButton.onclick = function () {
                showResourceDetail(resource.id);
            };

            action.appendChild(detailButton);

            // 예약 가능 자원
            if (resource.status === "AVAILABLE") {

                const reserveButton = document.createElement("button");

                reserveButton.textContent = "예약";

                reserveButton.onclick = function () {
                    selectResource(resource);
                };

                action.appendChild(reserveButton);
            }
        }

        if (result.content.length === 0) {

            const row = resourceList.insertRow();
            const cell = row.insertCell();

            cell.colSpan = 6;
            cell.textContent = "조회된 자원이 없습니다.";
        }

        currentPage = result.number;

        document.getElementById("pageInfo").textContent =
            (result.totalPages === 0 ? 0 : currentPage + 1)
            + " / " + result.totalPages;

        document.getElementById("prevPage").disabled =
            currentPage === 0;

        document.getElementById("nextPage").disabled =
            currentPage + 1 >= result.totalPages;

    } catch (error) {
        alert(error.message);
    }
}


// 자원 상세 조회
async function showResourceDetail(id) {

    try {
        const resource = await apiRequest("/api/resources/" + id);

        let detail =
            "자원 이름: " + resource.name + "\n" +
            "유형: " + resourceTypeName(resource.type) + "\n" +
            "위치: " + resource.location + "\n" +
            "상태: " + resourceStatusName(resource.status) + "\n" +
            "설명: " + (resource.description || "-") + "\n";

        if (resource.type === "ROOM") {

            detail +=
                "수용 인원: " + resource.capacity + "명\n" +
                "구비 시설: " + (resource.facilities || "-");

        } else if (resource.type === "EQUIPMENT") {

            detail +=
                "장비 분류: " + resource.category + "\n" +
                "모델명: " + resource.modelName + "\n" +
                "관리 번호: " + resource.assetNumber;
        }

        const detailBox =
            document.getElementById("resourceDetail");

        detailBox.textContent = detail;
        detailBox.hidden = false;

    } catch (error) {
        alert(error.message);
    }
}


// 예약 대상 자원 선택
function selectResource(resource) {

    document.getElementById("resourceId").value = resource.id;
    document.getElementById("selectedResource").value = resource.name;

    document.getElementById("reservation")
        .scrollIntoView({behavior: "smooth"});
}


// 자원 검색
document.getElementById("searchForm")
    .addEventListener("submit", function (event) {

        event.preventDefault();

        loadResources(0);
    });


// 자원 이전 페이지
document.getElementById("prevPage").onclick = function () {

    if (currentPage > 0) {
        loadResources(currentPage - 1);
    }
};


// 자원 다음 페이지
document.getElementById("nextPage").onclick = function () {

    loadResources(currentPage + 1);
};


// 예약 신청
document.getElementById("reservationForm")
    .addEventListener("submit", async function (event) {

        event.preventDefault();

        const resourceId = document.getElementById("resourceId").value;
        const startTime = document.getElementById("startTime").value;
        const endTime = document.getElementById("endTime").value;
        const purpose = document.getElementById("purpose").value;

        if (!resourceId) {
            alert("예약할 자원을 선택해주세요.");
            return;
        }

        if (startTime >= endTime) {
            alert("종료 시간은 시작 시간보다 늦어야 합니다.");
            return;
        }

        try {
            await apiRequest("/api/reservations", "POST", {
                resourceId: Number(resourceId),
                startTime: startTime,
                endTime: endTime,
                purpose: purpose
            });

            alert("예약 신청이 완료되었습니다. 관리자 승인 대기 상태입니다.");

            document.getElementById("reservationForm").reset();

            loadResources(currentPage);

            // 예약 신청 후 내 예약 목록 갱신
            loadMyReservations(0);

        } catch (error) {
            alert(error.message);
        }
    });


// 본인 예약 목록 조회 및 조건 검색
async function loadMyReservations(page = 0) {

    const params = new URLSearchParams();

    const status =
        document.getElementById("reservationStatus").value;

    const startDate =
        document.getElementById("reservationStartDate").value;

    const endDate =
        document.getElementById("reservationEndDate").value;

    const resourceId =
        document.getElementById("reservationResourceId").value;

    if (status) params.set("status", status);
    if (startDate) params.set("startDate", startDate);
    if (endDate) params.set("endDate", endDate);
    if (resourceId) params.set("resourceId", resourceId);

    params.set("page", page);
    params.set("size", pageSize);

    try {
        const result = await apiRequest("/api/reservations?" + params);

        const reservationList =
            document.getElementById("reservationList");

        reservationList.replaceChildren();

        for (const reservation of result.content) {

            const row = reservationList.insertRow();

            addCell(row, reservation.id);
            addCell(row, reservation.resourceId);
            addCell(row, formatDateTime(reservation.startTime));
            addCell(row, formatDateTime(reservation.endTime));
            addCell(row, reservation.purpose);
            addCell(row, reservationStatusName(reservation.status));

            const action = row.insertCell();

            // 상세 조회 버튼
            const detailButton = document.createElement("button");

            detailButton.textContent = "상세";

            detailButton.onclick = function () {
                showReservationDetail(reservation.id);
            };

            action.appendChild(detailButton);

            // 이용 시작 전 예약만 취소 가능
            const beforeStart =
                Date.now() < Date.parse(reservation.startTime + "+09:00");

            if (beforeStart &&
                (reservation.status === "PENDING" ||
                    reservation.status === "APPROVED")) {

                const cancelButton = document.createElement("button");

                cancelButton.textContent = "취소";
                cancelButton.style.backgroundColor = "#dc2626";

                cancelButton.onclick = function () {
                    cancelReservation(reservation.id);
                };

                action.appendChild(cancelButton);
            }
        }

        if (result.content.length === 0) {

            const row = reservationList.insertRow();
            const cell = row.insertCell();

            cell.colSpan = 7;
            cell.textContent = "조회된 예약 내역이 없습니다.";
        }

        reservationCurrentPage = result.number;

        document.getElementById("reservationPageInfo").textContent =
            (result.totalPages === 0 ? 0 : reservationCurrentPage + 1)
            + " / " + result.totalPages;

        document.getElementById("reservationPrevPage").disabled =
            reservationCurrentPage === 0;

        document.getElementById("reservationNextPage").disabled =
            reservationCurrentPage + 1 >= result.totalPages;

    } catch (error) {
        alert(error.message);
    }
}


// 본인 예약 상세 조회
async function showReservationDetail(id) {

    try {
        const reservation =
            await apiRequest("/api/reservations/" + id);

        const detail =
            "예약 번호: " + reservation.id + "\n" +
            "자원 번호: " + reservation.resourceId + "\n" +
            "시작 시간: " + formatDateTime(reservation.startTime) + "\n" +
            "종료 시간: " + formatDateTime(reservation.endTime) + "\n" +
            "사용 목적: " + reservation.purpose + "\n" +
            "예약 상태: " + reservationStatusName(reservation.status) + "\n" +
            "반려 사유: " + (reservation.rejectionReason || "-");

        const detailBox =
            document.getElementById("reservationDetail");

        detailBox.textContent = detail;
        detailBox.hidden = false;

    } catch (error) {
        alert(error.message);
    }
}


// 본인 예약 취소
async function cancelReservation(id) {

    if (!confirm("해당 예약을 취소하시겠습니까?")) {
        return;
    }

    try {
        await apiRequest(
            "/api/reservations/" + id + "/cancel",
            "PATCH"
        );

        alert("예약이 취소되었습니다.");

        document.getElementById("reservationDetail").hidden = true;

        loadMyReservations(0);

    } catch (error) {
        alert(error.message);
    }
}


// 예약 조건 검색
document.getElementById("reservationSearchForm")
    .addEventListener("submit", function (event) {

        event.preventDefault();

        loadMyReservations(0);
    });


// 예약 이전 페이지
document.getElementById("reservationPrevPage").onclick = function () {

    if (reservationCurrentPage > 0) {
        loadMyReservations(reservationCurrentPage - 1);
    }
};


// 예약 다음 페이지
document.getElementById("reservationNextPage").onclick = function () {

    loadMyReservations(reservationCurrentPage + 1);
};


// 페이지 초기 실행
if (showUserInfo()) {

    loadResources(0);

    loadMyReservations(0);
}
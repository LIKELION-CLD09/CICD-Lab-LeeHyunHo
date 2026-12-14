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

        const resourceList =
            document.getElementById("resourceList");

        resourceList.replaceChildren();

        for (const resource of result.content) {

            const row = resourceList.insertRow();

            addCell(row, resource.id);
            addCell(row, resource.name);
            addCell(row, resourceTypeName(resource.type));
            addCell(row, resource.location);

            // 자원 상태 선택
            const statusCell = row.insertCell();

            const statusSelect = document.createElement("select");

            const statuses = [
                "AVAILABLE",
                "MAINTENANCE",
                "UNAVAILABLE"
            ];

            for (const status of statuses) {

                const option = document.createElement("option");

                option.value = status;
                option.textContent = resourceStatusName(status);

                statusSelect.appendChild(option);
            }

            statusSelect.value = resource.status;

            statusCell.appendChild(statusSelect);

            // 상태 변경 버튼
            addActionButton(statusCell, "상태 변경", function () {
                changeResourceStatus(resource.id, statusSelect.value);
            });

            const action = row.insertCell();

            // 상세 및 수정 버튼
            addActionButton(action, "상세·수정", function () {
                editResource(resource.id);
            });

            // 비활성화 버튼
            addActionButton(action, "비활성화", function () {
                deactivateResource(resource.id);
            }, "#dc2626");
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


// 관리 버튼 생성
function addActionButton(cell, text, action, color) {

    const button = document.createElement("button");

    button.type = "button";
    button.textContent = text;
    button.onclick = action;

    if (color) {
        button.style.backgroundColor = color;
    }

    cell.appendChild(button);
}


// 자원 유형별 입력 영역 변경
function toggleResourceFields() {

    const type = document.getElementById("resourceType").value;
    const isRoom = type === "ROOM";

    document.getElementById("roomFields").hidden =
        !isRoom;

    document.getElementById("equipmentFields").hidden =
        isRoom;

    document.getElementById("capacity").required =
        isRoom;

    document.getElementById("category").required =
        !isRoom;

    document.getElementById("modelName").required =
        !isRoom;

    document.getElementById("assetNumber").required =
        !isRoom;

    // 선택하지 않은 자원 유형의 입력값 검증 제외
    document.getElementById("capacity").disabled = !isRoom;
    document.getElementById("facilities").disabled = !isRoom;

    document.getElementById("category").disabled = isRoom;
    document.getElementById("modelName").disabled = isRoom;
    document.getElementById("assetNumber").disabled = isRoom;
}


// 자원 유형 변경
document.getElementById("resourceType")
    .addEventListener("change", toggleResourceFields);


// 자원 등록 및 수정
document.getElementById("resourceForm")
    .addEventListener("submit", async function (event) {

        event.preventDefault();

        const id = document.getElementById("resourceId").value;
        const type = document.getElementById("resourceType").value;

        const data = {
            name: document.getElementById("resourceName").value,
            type: type,
            location: document.getElementById("resourceLocation").value,
            description: document.getElementById("resourceDescription").value
        };

        if (type === "ROOM") {

            data.capacity =
                Number(document.getElementById("capacity").value);

            data.facilities =
                document.getElementById("facilities").value;

        } else if (type === "EQUIPMENT") {

            data.category =
                document.getElementById("category").value;

            data.modelName =
                document.getElementById("modelName").value;

            data.assetNumber =
                document.getElementById("assetNumber").value;
        }

        try {

            if (id) {

                await apiRequest(
                    "/api/admin/resources/" + id,
                    "PUT",
                    data
                );

                alert("자원 정보가 수정되었습니다.");

            } else {

                await apiRequest(
                    "/api/admin/resources",
                    "POST",
                    data
                );

                alert("자원이 등록되었습니다.");
            }

            resetResourceForm();

            loadResources(0);

        } catch (error) {
            alert(error.message);
        }
    });


// 자원 상세 조회 및 수정 정보 불러오기
async function editResource(id) {

    try {
        const resource =
            await apiRequest("/api/resources/" + id);

        resetResourceForm();

        document.getElementById("resourceId").value =
            resource.id;

        document.getElementById("resourceType").value =
            resource.type;

        document.getElementById("resourceName").value =
            resource.name;

        document.getElementById("resourceLocation").value =
            resource.location;

        document.getElementById("resourceDescription").value =
            resource.description || "";

        if (resource.type === "ROOM") {

            document.getElementById("capacity").value =
                resource.capacity;

            document.getElementById("facilities").value =
                resource.facilities || "";

        } else if (resource.type === "EQUIPMENT") {

            document.getElementById("category").value =
                resource.category;

            document.getElementById("modelName").value =
                resource.modelName;

            document.getElementById("assetNumber").value =
                resource.assetNumber;
        }

        // 기존 자원 유형 변경 불가
        document.getElementById("resourceType").disabled =
            true;

        document.getElementById("formTitle").textContent =
            "자원 정보 수정";

        document.getElementById("saveButton").textContent =
            "수정 완료";

        toggleResourceFields();

        document.getElementById("resourceEdit")
            .scrollIntoView({behavior: "smooth"});

    } catch (error) {
        alert(error.message);
    }
}


// 자원 등록 폼 초기화
function resetResourceForm() {

    document.getElementById("resourceForm").reset();

    document.getElementById("resourceId").value = "";

    document.getElementById("resourceType").disabled =
        false;

    document.getElementById("formTitle").textContent =
        "자원 등록";

    document.getElementById("saveButton").textContent =
        "자원 등록";

    toggleResourceFields();
}


// 자원 상태 변경
async function changeResourceStatus(id, status) {

    if (!confirm("자원 상태를 변경하시겠습니까?")) {

        loadResources(currentPage);
        return;
    }

    try {
        await apiRequest(
            "/api/admin/resources/" + id + "/status",
            "PATCH",
            {
                status: status
            }
        );

        alert("자원 상태가 변경되었습니다.");

        loadResources(0);

    } catch (error) {

        alert(error.message);

        loadResources(currentPage);
    }
}


// 자원 비활성화
async function deactivateResource(id) {

    if (!confirm("해당 자원을 비활성화하시겠습니까?")) {
        return;
    }

    try {
        await apiRequest(
            "/api/admin/resources/" + id,
            "DELETE"
        );

        alert("자원이 비활성화되었습니다.");

        resetResourceForm();

        loadResources(0);

    } catch (error) {
        alert(error.message);
    }
}


// 자원 조건 검색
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



// ==============================
// 관리자 예약 관리
// ==============================


// 전체 예약 목록 조회 및 조건 검색
async function loadReservations(page = 0) {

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
        const result =
            await apiRequest("/api/admin/reservations?" + params);

        const reservationList =
            document.getElementById("reservationList");

        reservationList.replaceChildren();

        for (const reservation of result.content) {

            const row = reservationList.insertRow();

            addCell(row, reservation.id);
            addCell(row, reservation.userId);
            addCell(row, reservation.resourceId);
            addCell(row, formatDateTime(reservation.startTime));
            addCell(row, formatDateTime(reservation.endTime));
            addCell(row, reservation.purpose);
            addCell(row, reservationStatusName(reservation.status));

            const action = row.insertCell();

            const beforeStart =
                Date.now() < Date.parse(reservation.startTime + "+09:00");

            // 상세 조회
            addActionButton(action, "상세", function () {
                showReservationDetail(reservation.id);
            });

            // 승인 대기 상태
            if (reservation.status === "PENDING") {

                // 이용 시작 전 승인 가능
                if (beforeStart) {

                    addActionButton(action, "승인", function () {
                        approveReservation(reservation.id);
                    }, "#16a34a");
                }

                addActionButton(action, "반려", function () {
                    rejectReservation(reservation.id);
                }, "#dc2626");
            }

            // 승인 상태 및 이용 시작 이전
            if (reservation.status === "APPROVED" && beforeStart) {

                addActionButton(action, "승인 철회", function () {
                    revokeApproval(reservation.id);
                }, "#d97706");
            }

            // 승인 상태 및 이용 시작 이후
            if (reservation.status === "APPROVED" && !beforeStart) {

                addActionButton(action, "반납 완료", function () {
                    completeReservation(reservation.id);
                }, "#16a34a");

                addActionButton(action, "노쇼", function () {
                    noShowReservation(reservation.id);
                }, "#dc2626");
            }
        }

        if (result.content.length === 0) {

            const row = reservationList.insertRow();
            const cell = row.insertCell();

            cell.colSpan = 8;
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


// 관리자 예약 상세 조회
async function showReservationDetail(id) {

    try {
        const reservation =
            await apiRequest("/api/admin/reservations/" + id);

        const detail =
            "예약 번호: " + reservation.id + "\n" +
            "직원 번호: " + reservation.userId + "\n" +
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


// 예약 승인
async function approveReservation(id) {

    if (!confirm("해당 예약을 승인하시겠습니까?")) {
        return;
    }

    await changeReservation(
        id,
        "approve",
        null,
        "예약이 승인되었습니다."
    );
}


// 예약 승인 철회
async function revokeApproval(id) {

    if (!confirm("승인을 철회하고 승인 대기 상태로 되돌리시겠습니까?")) {
        return;
    }

    await changeReservation(
        id,
        "revoke",
        null,
        "예약 승인이 철회되었습니다."
    );
}


// 예약 반려
async function rejectReservation(id) {

    const reason = prompt("예약 반려 사유를 입력해주세요.");

    if (reason === null) {
        return;
    }

    if (!reason.trim()) {
        alert("반려 사유를 입력해주세요.");
        return;
    }

    if (reason.trim().length > 255) {
        alert("반려 사유는 255자 이하로 입력해주세요.");
        return;
    }

    await changeReservation(
        id,
        "reject",
        {
            rejectionReason: reason.trim()
        },
        "예약이 반려되었습니다."
    );
}


// 반납 완료
async function completeReservation(id) {

    if (!confirm("해당 예약을 반납 완료 처리하시겠습니까?")) {
        return;
    }

    await changeReservation(
        id,
        "complete",
        null,
        "반납 완료 처리되었습니다."
    );
}


// 노쇼 처리
async function noShowReservation(id) {

    if (!confirm("실제 미방문을 확인하셨습니까? 노쇼 처리하시겠습니까?")) {
        return;
    }

    await changeReservation(
        id,
        "no-show",
        null,
        "노쇼 처리되었습니다."
    );
}


// 공통 예약 상태 변경 API 요청
async function changeReservation(id, action, data, message) {

    try {
        await apiRequest(
            "/api/admin/reservations/" + id + "/" + action,
            "PATCH",
            data
        );

        alert(message);

        document.getElementById("reservationDetail").hidden = true;

        loadReservations(0);

        loadResources(currentPage);

    } catch (error) {
        alert(error.message);
    }
}


// 예약 조건 검색
document.getElementById("reservationSearchForm")
    .addEventListener("submit", function (event) {

        event.preventDefault();

        loadReservations(0);
    });


// 예약 이전 페이지
document.getElementById("reservationPrevPage").onclick = function () {

    if (reservationCurrentPage > 0) {
        loadReservations(reservationCurrentPage - 1);
    }
};


// 예약 다음 페이지
document.getElementById("reservationNextPage").onclick = function () {

    loadReservations(reservationCurrentPage + 1);
};


// 페이지 초기 실행
if (showUserInfo()) {

    toggleResourceFields();

    loadResources(0);

    loadReservations(0);
}
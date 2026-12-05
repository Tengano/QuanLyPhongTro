/* KN - hành vi giao diện dùng chung */
document.addEventListener("DOMContentLoaded", function () {
    // Tự động ẩn thông báo sau 8 giây, cho phép đóng bằng tay
    document.querySelectorAll(".alert").forEach(function (alert) {
        var close = alert.querySelector(".alert-close");
        if (close) {
            close.addEventListener("click", function () {
                alert.remove();
            });
        }
        window.setTimeout(function () {
            alert.style.transition = "opacity .4s ease";
            alert.style.opacity = "0";
            window.setTimeout(function () {
                alert.remove();
            }, 400);
        }, 8000);
    });

    // Xác nhận trước khi xóa / kết thúc
    document.querySelectorAll("[data-confirm]").forEach(function (element) {
        element.addEventListener("click", function (event) {
            if (!window.confirm(element.getAttribute("data-confirm"))) {
                event.preventDefault();
            }
        });
    });

    // In hóa đơn
    document.querySelectorAll("[data-print]").forEach(function (element) {
        element.addEventListener("click", function () {
            window.print();
        });
    });

    // Chọn phòng -> tự điền tiền thuê nếu còn trống
    var roomSelect = document.getElementById("roomSelect");
    var rentInput = document.querySelector('input[name="monthlyRent"]');
    if (roomSelect && rentInput) {
        roomSelect.addEventListener("change", function () {
            var option = roomSelect.options[roomSelect.selectedIndex];
            var price = option ? option.getAttribute("data-price") : null;
            if (price && (!rentInput.value || rentInput.value === "0")) {
                rentInput.value = price;
            }
        });
    }

    // Xem trước tổng tiền hóa đơn
    var invoiceForm = document.getElementById("invoiceForm");
    var preview = document.getElementById("invoiceTotalPreview");
    if (invoiceForm && preview) {
        var fields = ["roomFee", "electricOld", "electricNew", "electricPrice",
            "waterOld", "waterNew", "waterPrice", "otherFee"];
        var read = function (name) {
            var input = invoiceForm.querySelector('[name="' + name + '"]');
            var value = input ? parseFloat(input.value) : 0;
            return isNaN(value) ? 0 : value;
        };
        var format = function (value) {
            return value.toLocaleString("vi-VN") + " đ";
        };
        var update = function () {
            var electricUsage = Math.max(0, read("electricNew") - read("electricOld"));
            var waterUsage = Math.max(0, read("waterNew") - read("waterOld"));
            var total = read("roomFee") + electricUsage * read("electricPrice")
                + waterUsage * read("waterPrice") + read("otherFee");
            preview.textContent = format(total);
        };
        fields.forEach(function (name) {
            var input = invoiceForm.querySelector('[name="' + name + '"]');
            if (input) {
                input.addEventListener("input", update);
            }
        });
        update();
    }
});

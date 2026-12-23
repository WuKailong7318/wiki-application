/*
 * BIT235 Object Oriented Programming - Assessment 2 Part B
 * Student: Wu Kailong (S1580792), Class IT1
 *
 * Client side validation. It stops an empty or over-long form being sent to the
 * server, which saves a round trip; the same rules are repeated in the service
 * layer because JavaScript can be switched off in the browser.
 */
document.addEventListener("DOMContentLoaded", function () {

    var forms = document.querySelectorAll("form[data-validate]");

    for (var i = 0; i < forms.length; i++) {
        forms[i].addEventListener("submit", function (event) {
            var message = checkForm(this);
            var errorBox = this.querySelector("#clientError");

            if (message !== "") {
                event.preventDefault();
                if (errorBox) {
                    errorBox.textContent = message;
                    errorBox.hidden = false;
                }
            } else if (errorBox) {
                errorBox.hidden = true;
            }
        });
    }

    /**
     * Checks every field that carries a data-field attribute.
     *
     * @param form the form that is about to be submitted
     * @returns {string} the first problem found, or an empty string when the form is valid
     */
    function checkForm(form) {

        var fields = form.querySelectorAll("[data-field]");

        for (var i = 0; i < fields.length; i++) {
            var field = fields[i];
            var value = (field.value || "").trim();
            var name = field.getAttribute("data-field");

            if (name === "title" && value === "") {
                field.focus();
                return "Please enter a title.";
            }

            if (name === "content" && value === "") {
                field.focus();
                return "Please enter the article text.";
            }

            if (name === "category" && value === "") {
                field.focus();
                return "Please choose a category.";
            }

            if (name === "name" && value === "") {
                field.focus();
                return "Please enter a category name.";
            }

            if (!field.validity.valid) {
                field.focus();
                return "Please check the value of " + name + ".";
            }
        }

        // The login form only has username and password, both of them required
        var username = form.querySelector("#username");
        var password = form.querySelector("#password");

        if (username && username.value.trim() === "") {
            username.focus();
            return "Please enter your username.";
        }

        if (password && password.value === "") {
            password.focus();
            return "Please enter your password.";
        }

        return "";
    }
});

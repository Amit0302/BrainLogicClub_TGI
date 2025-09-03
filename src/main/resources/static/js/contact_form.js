// JS for Contact Form
document.addEventListener('DOMContentLoaded', function () {
    const contactForm = document.getElementById('contactForm');
    const loadingOverlay = document.getElementById('loadingOverlay');
    const popup = document.getElementById('formSubmissionPopup');
    const popupMessage = document.getElementById('popupMessageText');
    const popupCloseButton = document.getElementById('popupCloseButton');

    if (contactForm) {
        contactForm.addEventListener('submit', function (event) {
            event.preventDefault();

            loadingOverlay.style.display = 'flex';

            const formData = new FormData(contactForm);
            const object = {};
            formData.forEach((value, key) => {
                object[key] = value;
            });
            const json = JSON.stringify(object);

            fetch('https://api.web3forms.com/submit', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Accept': 'application/json'
                },
                body: json
            })
            .then(async (response) => {
                let jsonResponse = await response.json();
                if (response.status == 200) {
                    showSubmissionPopup(jsonResponse.message || "Message sent successfully!", 'green', true);
                } else {
                    throw new Error(jsonResponse.message || "Form submission failed.");
                }
            })
            .catch(error => {
                console.error(error);
                showSubmissionPopup(error.message || 'Message failed to send.', 'red', false);
            })
            .finally(() => {
                loadingOverlay.style.display = 'none';
            });
        });
    }

    function showSubmissionPopup(message, color, resetForm) {
        popupMessage.textContent = message;
        popupMessage.style.color = color;
        popup.style.display = 'flex';

        popupCloseButton.onclick = function() {
            popup.style.display = 'none';
            if (resetForm) {
                contactForm.reset();
            }
        };
    }
});
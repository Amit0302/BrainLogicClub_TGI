document.addEventListener("DOMContentLoaded", function () {
    const form = document.querySelector("form");
    const submitBtn = form.querySelector("input[type='submit']");
    
    // Input fields
    const fields = {
        name: form.querySelector("#name"),
        email: form.querySelector("#email"),
        collegeEmail: form.querySelector("#microsoft-mail"),
        regNumber: form.querySelector("#registration-number"),
        contact: form.querySelector("#contact-number"),
        whatsapp: form.querySelector("#whatsapp-number"),
        about: form.querySelector("#about-yourself"),
        password: form.querySelector("input[name='password']"),
        confirmPassword: form.querySelectorAll("input[type='password']")[1]
    };

    // Message container generator
    const addMessageSpan = (input) => {
        let msg = document.createElement("div");
        msg.className = "field-hint";
        msg.style.color = "yellow";
        msg.style.fontSize = "14px";
        msg.style.marginTop = "-18px";
        msg.style.marginBottom = "15px";
        input.insertAdjacentElement("afterend", msg);
        return msg;
    };

    const messages = {};
    for (let key in fields) {
        messages[key] = addMessageSpan(fields[key]);
    }

    const validators = {
        name: (val) => {
            if (!val.trim()) return "Name is required";
            if (!/^[A-Za-z]+(\s[A-Za-z]+)+$/.test(val.trim())) return "Enter full name";
            return "";
        },
        email: (val) => {
            if (!val.trim()) return "Email is required";
            if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(val)) return "Enter a valid email address";
            return "";
        },
        collegeEmail: (val) => {
            if (!val.trim()) return "College email is required";
            if (!val.endsWith("@trident.ac.in")) return "Enter a Valid College Mail";
            return "";
        },
        regNumber: (val) => {
            if (!val.trim()) return "Registration number is required";
            if (!/^\d+$/.test(val)) return "Only numbers allowed";
            return "";
        },
        contact: (val) => {
            if (!val.trim()) return "Contact number is required";
            if (!/^\d{10}$/.test(val)) return "Must be exactly 10 digits";
            return "";
        },
        whatsapp: (val) => {
            if (!val.trim()) return "WhatsApp number is required";
            if (!/^\d{10}$/.test(val)) return "Must be exactly 10 digits";
            return "";
        },
        about: (val) => {
            if (!val.trim()) return "About section is required";
            if (val.trim().length < 150) return "Minimum 150 characters required";
            return "";
        },
        password: (val) => {
            if (!val.trim()) return "Password is required";
            if (!/^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[\W_]).{8,}$/.test(val)) {
                return "Must contain uppercase, lowercase, number, special character (min 8)";
            }
            return "";
        },
        confirmPassword: (val) => {
            if (!val.trim()) return "Confirm your password";
            if (val !== fields.password.value) return "Passwords do not match";
            return "";
        }
    };

    const validateField = (key) => {
        const val = fields[key].value;
        const error = validators[key](val);
        messages[key].textContent = error;
        return !error;
    };

    const validateForm = () => {
        let valid = true;
        for (let key in fields) {
            if (!validateField(key)) valid = false;
        }

        if (valid) {
            submitBtn.disabled = false;
            submitBtn.style.cursor = "pointer";
            submitBtn.style.opacity = "1";
        } else {
            submitBtn.disabled = true;
            submitBtn.style.cursor = "not-allowed";
            submitBtn.style.opacity = "0.6";
        }
    };

    // Attach input listeners
    for (let key in fields) {
        fields[key].addEventListener("input", () => {
            validateField(key);
            validateForm();
        });
    }

    // Initial state
    validateForm();

    // On submit
    form.addEventListener("submit", function () {
        submitBtn.disabled = true;
        submitBtn.value = "Please wait...";
        submitBtn.style.opacity = "0.6";
        submitBtn.style.cursor = "not-allowed";
    });
});

  function toggleOtherInput(selectElement) {
    const otherInputDiv = document.getElementById("other-input");
    if (selectElement.value === "Other") {
      otherInputDiv.style.display = "block";
    } else {
      otherInputDiv.style.display = "none";
      document.getElementById("other_branch").value = ""; // Clear if not needed
    }
  }

document.addEventListener('DOMContentLoaded', function () {
  const fileInput = document.getElementById('fileUpload');
  const errorDiv = document.getElementById('file-error');

  fileInput.addEventListener('change', function () {
    const file = this.files[0];
    errorDiv.textContent = ''; // Clear previous error

    if (file) {
      const maxSize = 0.1 * 1024 * 1024; // 100kb


      if (file.size > maxSize) {
        errorDiv.textContent = 'File must be less than 100KB.';
        this.value = '';
        return;
      }
    }
  });
});
  

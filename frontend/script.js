const API_URL = "https://blood-donation-platform-production-5e3d.up.railway.app";

const donorForm = document.getElementById("donorForm");
const message = document.getElementById("message");

donorForm.addEventListener("submit", async function (event) {

    event.preventDefault();

    const donor = {
        name: document.getElementById("name").value,
        bloodGroup: document.getElementById("bloodGroup").value,
        phone: document.getElementById("phone").value,
        city: document.getElementById("city").value
    };

    try {

        const response = await fetch(API_URL + "/api/donors", {
            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify(donor)
        });

        if (!response.ok) {
            throw new Error("Server returned an error");
        }

        const result = await response.json();

        console.log("Donor registered:", result);

        message.textContent = "Donor registered successfully!";

        donorForm.reset();

    } catch (error) {

        console.error("Error:", error);

        message.textContent =
            "Unable to register donor. Please check the backend.";

    }

});
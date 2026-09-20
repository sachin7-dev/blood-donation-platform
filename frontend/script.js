const donorForm = document.getElementById("donorForm");
const message = document.getElementById("message");

if (donorForm) {

    donorForm.addEventListener("submit", async function (event) {

        event.preventDefault();

        message.textContent = "Registering donor...";

        const donor = {

            name: document
                .getElementById("name")
                .value
                .trim(),

            bloodGroup: document
                .getElementById("bloodGroup")
                .value
                .trim()
                .toUpperCase(),

            phone: document
                .getElementById("phone")
                .value
                .trim(),

            city: document
                .getElementById("city")
                .value
                .trim(),

            available: true
        };

        try {

            const response = await fetch(
                API_URL + "/api/donors",
                {
                    method: "POST",

                    headers: {
                        "Content-Type": "application/json"
                    },

                    body: JSON.stringify(donor)
                }
            );

            if (!response.ok) {

                throw new Error(
                    "Server returned HTTP " +
                    response.status
                );
            }

            const result = await response.json();

            console.log("Donor registered:", result);

            message.textContent =
                "Donor registered successfully!";

            message.className = "success";

            donorForm.reset();

        } catch (error) {

            console.error("Donor registration error:", error);

            message.textContent =
                "Unable to register donor. Please check the backend.";

            message.className = "error";
        }
    });
}
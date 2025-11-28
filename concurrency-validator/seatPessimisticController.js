const axios = require("axios");
const fs = require("fs");
const path = require("path");

async function hitAllPessimisticSeatBookings() {
    const URL = "http://localhost:8080/seat/book/pessimistic";
    const LOG = path.join(__dirname, "seatBookingPessimisticResults.log");

    // Clear previous log
    fs.writeFileSync(LOG, "");

    function log(index, requestInfo, data) {
        fs.appendFileSync(
            LOG,
            `\n[${index}] ----------------------\nREQUEST: ${JSON.stringify(requestInfo, null, 2)}\nRESPONSE: ${JSON.stringify(data, null, 2)}\n`
        );
    }

    const totalCalls = 10;

    const requests = Array.from({ length: totalCalls }, (_, i) => {
        const seatId = 336;  // same seat id to test locking concurrency
        const user = `Manish_${i + 1}`;

        const requestBody = {
            seatId,
            updatedBy: user
        };

        return axios.post(URL, requestBody)
            .then(res => log(i + 1, requestBody, res.data))
            .catch(err => log(i + 1, requestBody, err.response?.data || err.message));
    });

    console.log(`Sending ${totalCalls} parallel pessimistic seat booking requests...`);
    await Promise.all(requests);
    console.log("Done! Check seat_booking_results.log");
}

hitAllPessimisticSeatBookings();

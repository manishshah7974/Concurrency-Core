const axios = require("axios");
const fs = require("fs");
const path = require("path");

async function hitAllInParallel() {
    const URL = "http://localhost:8080/seat/book/optimistic";
    const LOG = path.join(__dirname, "results.log");

    // clear log
    fs.writeFileSync(LOG, "");

    function log(index, requestInfo, data) {
        fs.appendFileSync(
            LOG,
            `\n[${index}] ----------------------\nREQUEST: ${JSON.stringify(requestInfo, null, 2)}\nRESPONSE: ${JSON.stringify(data, null, 2)}\n`
        );
    }

    const totalCalls = 42; // 20 seats × 2 rounds
    const requests = Array.from({ length: totalCalls }, (_, i) => {
        const seatId = (i % 20) + 1;      // 1..20 then repeat
        const runNumber = Math.floor(i / 20) + 1;  // Run 1 or Run 2
        const user = `Manish_Run_${runNumber}_Seat_${seatId}`;

        const requestBody = {
            seatId,
            updatedBy: user
        };

        return axios.post(URL, requestBody)
            .then(res => log(i + 1, requestBody, res.data))
            .catch(err => log(i + 1, requestBody, err.response?.data || err.message));
    });

    console.log(`Sending ${totalCalls} parallel requests...`);
    await Promise.all(requests);
    console.log("Done! Check results.log");
}

hitAllInParallel();

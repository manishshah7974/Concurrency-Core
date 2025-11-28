const axios = require("axios");
const fs = require("fs");
const path = require("path");

async function hitAllInventoryUpdates() {
    const URL = "http://localhost:8080/inventory/update/pessimistic";
    const LOG = path.join(__dirname, "inventory_pessimistic_results.log");

    // Clear previous log
    fs.writeFileSync(LOG, "");

    function log(index, requestInfo, data) {
        fs.appendFileSync(
            LOG,
            `\n[${index}] ----------------------\nREQUEST: ${JSON.stringify(requestInfo, null, 2)}\nRESPONSE: ${JSON.stringify(data, null, 2)}\n`
        );
    }

    const totalCalls = 102; // Number of parallel requests

    const requests = Array.from({ length: totalCalls }, (_, i) => {
        // For variation, just deduct 1 from inventoryId cycling from 1 to 20
        const inventoryId = (i % 20) + 1;
        const runNumber = Math.floor(i / 20) + 1;
        const user = `Manish_Run_${runNumber}_Inventory_${inventoryId}`;

        const requestBody = {
            inventoryId: 1,
            quantityToDeduct: 1,
            updatedBy: user
        };

        return axios.post(URL, requestBody)
            .then(res => log(i + 1, requestBody, res.data))
            .catch(err => log(i + 1, requestBody, err.response?.data || err.message));
    });

    console.log(`Sending ${totalCalls} parallel inventory update requests...`);
    await Promise.all(requests);
    console.log("Done! Check inventory_results.log");
}

hitAllInventoryUpdates();

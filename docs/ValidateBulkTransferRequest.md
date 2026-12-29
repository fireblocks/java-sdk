

# ValidateBulkTransferRequest


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**clientRequestId** | **String** | Idempotency key for this validation start. Reusing it with different content returns 409. |  |
|**expectedSimulationId** | **UUID** | The current &#x60;simulation.simulationId&#x60; of the bulk transfer. Omit when the bulk transfer was never validated; required to validate again. |  [optional] |






# InvestAverageAnnualTotalReturns

Standardized returns at net asset value. A null horizon means the fund is younger than that period, not a zero return.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**asOf** | **OffsetDateTime** | The calendar quarter end the returns are measured to (ISO 8601). |  |
|**oneYear** | **BigDecimal** | 1-year average annual total return, as a percentage. Can be negative. |  |
|**threeYear** | **BigDecimal** | 3-year average annual total return, as a percentage. Null when the fund is younger. |  |
|**fiveYear** | **BigDecimal** | 5-year average annual total return, as a percentage. Null when the fund is younger. |  |
|**tenYear** | **BigDecimal** | 10-year average annual total return, as a percentage. Null when the fund is younger. |  |
|**sinceInception** | **BigDecimal** | Average annual total return since the inception date, as a percentage. |  |




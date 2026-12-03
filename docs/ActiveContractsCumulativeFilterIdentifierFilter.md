

# ActiveContractsCumulativeFilterIdentifierFilter

Exactly one of a template, an interface or a wildcard filter.

## oneOf schemas
* [ActiveContractsInterfaceFilter](ActiveContractsInterfaceFilter.md)
* [ActiveContractsTemplateFilter](ActiveContractsTemplateFilter.md)
* [ActiveContractsWildcardFilter](ActiveContractsWildcardFilter.md)

## Example
```java
// Import classes:
import com.fireblocks.sdk.model.ActiveContractsCumulativeFilterIdentifierFilter;
import com.fireblocks.sdk.model.ActiveContractsInterfaceFilter;
import com.fireblocks.sdk.model.ActiveContractsTemplateFilter;
import com.fireblocks.sdk.model.ActiveContractsWildcardFilter;

public class Example {
    public static void main(String[] args) {
        ActiveContractsCumulativeFilterIdentifierFilter exampleActiveContractsCumulativeFilterIdentifierFilter = new ActiveContractsCumulativeFilterIdentifierFilter();

        // create a new ActiveContractsInterfaceFilter
        ActiveContractsInterfaceFilter exampleActiveContractsInterfaceFilter = new ActiveContractsInterfaceFilter();
        // set ActiveContractsCumulativeFilterIdentifierFilter to ActiveContractsInterfaceFilter
        exampleActiveContractsCumulativeFilterIdentifierFilter.setActualInstance(exampleActiveContractsInterfaceFilter);
        // to get back the ActiveContractsInterfaceFilter set earlier
        ActiveContractsInterfaceFilter testActiveContractsInterfaceFilter = (ActiveContractsInterfaceFilter) exampleActiveContractsCumulativeFilterIdentifierFilter.getActualInstance();

        // create a new ActiveContractsTemplateFilter
        ActiveContractsTemplateFilter exampleActiveContractsTemplateFilter = new ActiveContractsTemplateFilter();
        // set ActiveContractsCumulativeFilterIdentifierFilter to ActiveContractsTemplateFilter
        exampleActiveContractsCumulativeFilterIdentifierFilter.setActualInstance(exampleActiveContractsTemplateFilter);
        // to get back the ActiveContractsTemplateFilter set earlier
        ActiveContractsTemplateFilter testActiveContractsTemplateFilter = (ActiveContractsTemplateFilter) exampleActiveContractsCumulativeFilterIdentifierFilter.getActualInstance();

        // create a new ActiveContractsWildcardFilter
        ActiveContractsWildcardFilter exampleActiveContractsWildcardFilter = new ActiveContractsWildcardFilter();
        // set ActiveContractsCumulativeFilterIdentifierFilter to ActiveContractsWildcardFilter
        exampleActiveContractsCumulativeFilterIdentifierFilter.setActualInstance(exampleActiveContractsWildcardFilter);
        // to get back the ActiveContractsWildcardFilter set earlier
        ActiveContractsWildcardFilter testActiveContractsWildcardFilter = (ActiveContractsWildcardFilter) exampleActiveContractsCumulativeFilterIdentifierFilter.getActualInstance();
    }
}
```



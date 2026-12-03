

# CantonCallJsCommandsCommandsInner

## oneOf schemas
* [CantonCallCreateCommandItem](CantonCallCreateCommandItem.md)
* [CantonCallExerciseCommandItem](CantonCallExerciseCommandItem.md)

## Example
```java
// Import classes:
import com.fireblocks.sdk.model.CantonCallJsCommandsCommandsInner;
import com.fireblocks.sdk.model.CantonCallCreateCommandItem;
import com.fireblocks.sdk.model.CantonCallExerciseCommandItem;

public class Example {
    public static void main(String[] args) {
        CantonCallJsCommandsCommandsInner exampleCantonCallJsCommandsCommandsInner = new CantonCallJsCommandsCommandsInner();

        // create a new CantonCallCreateCommandItem
        CantonCallCreateCommandItem exampleCantonCallCreateCommandItem = new CantonCallCreateCommandItem();
        // set CantonCallJsCommandsCommandsInner to CantonCallCreateCommandItem
        exampleCantonCallJsCommandsCommandsInner.setActualInstance(exampleCantonCallCreateCommandItem);
        // to get back the CantonCallCreateCommandItem set earlier
        CantonCallCreateCommandItem testCantonCallCreateCommandItem = (CantonCallCreateCommandItem) exampleCantonCallJsCommandsCommandsInner.getActualInstance();

        // create a new CantonCallExerciseCommandItem
        CantonCallExerciseCommandItem exampleCantonCallExerciseCommandItem = new CantonCallExerciseCommandItem();
        // set CantonCallJsCommandsCommandsInner to CantonCallExerciseCommandItem
        exampleCantonCallJsCommandsCommandsInner.setActualInstance(exampleCantonCallExerciseCommandItem);
        // to get back the CantonCallExerciseCommandItem set earlier
        CantonCallExerciseCommandItem testCantonCallExerciseCommandItem = (CantonCallExerciseCommandItem) exampleCantonCallJsCommandsCommandsInner.getActualInstance();
    }
}
```



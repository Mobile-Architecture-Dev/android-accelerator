import Foundation
import KitchenKit

let kitchen = Kitchen()

// 1. The default argument is gone. Swift has to pass both.
print("order:", kitchen.order(dish: "Soup", count: 1))

// 2. suspend becomes async, and @Throws becomes a Swift error.
print("cook:", try await kitchen.cook(dish: "Soup"))
do {
    _ = try await kitchen.cook(dish: "Cake")
} catch let error as NSError {
    print("cook:", error.localizedDescription, "|", type(of: error.userInfo["KotlinException"]!))
}

// 3. The sealed interface is an ordinary protocol: the compiler insists on a default.
func text(_ state: OrderState) -> String {
    switch state {
    case is OrderStateWaiting: return "waiting"
    case let cooking as OrderStateCooking: return "cooking, \(cooking.minutesLeft) min"
    case let ready as OrderStateReady: return "ready, table \(ready.table?.intValue ?? 0)"
    default: return "???"
    }
}

// 4. The flow, through our own bridge. A function, because Swift can't extend an Objective-C generic like this.
func values<T: AnyObject>(_ flow: SwiftFlow<T>) -> AsyncThrowingStream<T, Error> {
    AsyncThrowingStream { continuation in
        let subscription = flow.watch(
            onEach: { continuation.yield($0) },
            onError: { continuation.finish(throwing: $0.asError()) },
            onDone: { continuation.finish() }
        )
        continuation.onTermination = { _ in subscription.cancel() }
    }
}
for try await state in values(kitchen.trackForSwift(dish: "Soup")) {
    print("track:", text(state))
}

// 5. Without @Throws, an exception ends the process.
if CommandLine.arguments.contains("taste") {
    print("taste:", kitchen.taste(dish: "Cake"))
}

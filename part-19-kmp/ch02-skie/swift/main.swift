import Foundation
import KitchenKit

let kitchen = Kitchen()

// The default argument is still a problem: it is off in SKIE until you ask for it.
print("order:", kitchen.order(dish: "Soup", count: 1))

// The flow is an AsyncSequence, and the switch needs no default.
for await state in kitchen.track(dish: "Soup") {
    switch onEnum(of: state) {
    case .waiting: print("track: waiting")
    case .cooking(let cooking): print("track: cooking, \(cooking.minutesLeft) min")
    case .ready(let ready): print("track: ready, table \(ready.table?.intValue ?? 0)")
    }
}

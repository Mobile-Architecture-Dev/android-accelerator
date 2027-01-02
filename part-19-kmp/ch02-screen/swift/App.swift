import MenuScreen
import SwiftUI

struct MenuCardView: UIViewControllerRepresentable {
    let dish: String
    let price: String
    let onOrder: (Int) -> Void

    func makeUIViewController(context: Context) -> UIViewController {
        MenuCardControllerKt.menuCardController(dish: dish, price: price) { onOrder($0.intValue) }
    }
    func updateUIViewController(_ controller: UIViewController, context: Context) {}
}

struct ContentView: View {
    @State private var count = 1

    var body: some View {
        NavigationStack {
            VStack {
                MenuCardView(dish: "Soup", price: "$12.50") { count = $0 }
                    .frame(height: 220)
                Text("SwiftUI knows: \(count)").accessibilityIdentifier("count")
                Spacer()
            }
            .navigationTitle("Today's menu")
        }
    }
}

@main
struct MenuApp: App {
    var body: some Scene { WindowGroup { ContentView() } }
}

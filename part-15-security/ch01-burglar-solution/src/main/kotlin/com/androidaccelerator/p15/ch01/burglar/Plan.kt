package com.androidaccelerator.p15.ch01.burglar

/** Who controls a place? Everything inside one zone trusts each other. */
enum class Zone { PHONE_APP, OTHER_APPS, NETWORK, OUR_SERVER, PARTNER }

enum class Kind { PERSON, PROCESS, STORE }

data class Place(val name: String, val zone: Zone, val kind: Kind)

/** Data on its way from one place to another. [secret]: reading it would already be a problem. */
data class Flow(val from: Place, val to: Place, val data: String, val secret: Boolean = false, val changesSomething: Boolean = false)

enum class Stride(val question: String) {
    SPOOFING("Are you who you say you are?"),
    TAMPERING("Did somebody change it on the way?"),
    REPUDIATION("Can somebody say later that it wasn't them?"),
    INFORMATION_DISCLOSURE("Who else can read it?"),
    DENIAL_OF_SERVICE("What if a million of them come?"),
    ELEVATION_OF_PRIVILEGE("Can somebody do more than they're allowed to?"),
}

data class Threat(val flow: Flow, val type: Stride)

/** What we do against it. A defence that runs on the attacker's side of the border doesn't count. */
data class Defence(val against: Stride, val data: String, val enforcedIn: Zone, val what: String)

interface BurglarsMap {
    /** All questions that this plan raises. */
    fun threats(flows: List<Flow>): List<Threat>

    /** The questions that nobody has answered yet, the most dangerous flow first. */
    fun open(flows: List<Flow>, defences: List<Defence>): List<Threat>
}

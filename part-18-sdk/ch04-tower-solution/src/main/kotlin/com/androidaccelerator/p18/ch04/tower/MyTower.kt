package com.androidaccelerator.p18.ch04.tower

class MyTower : Tower {
    override fun check(shell: Shell, arrivals: List<Arrival>): Clearance {
        val wishes: Map<String, List<Pair<String, Version>>> = arrivals
            .flatMap { sdk -> sdk.needs.map { (library, version) -> library to (sdk.name to version) } }
            .groupBy({ it.first }, { it.second }).toSortedMap()
        val versions = shell.pinned + wishes.mapValues { (library, asked) -> shell.pinned[library] ?: asked.maxOf { it.second } }

        val problems = buildList {
            wishes.forEach { (library, asked) ->
                val chosen = versions.getValue(library)
                if (library !in shell.pinned) add("$library: nobody has decided on a version")
                asked.forEach { (sdk, version) ->
                    if (version.major != chosen.major) add("$library: $sdk was built for $version, the app contains $chosen")
                    else if (version > chosen) add("$library: $sdk needs at least $version, the app contains $chosen")
                }
            }
            val offered = (arrivals.flatMap { sdk -> sdk.offers.map { it to sdk.name } } + shell.offers.map { it to "shell" }).groupBy({ it.first }, { it.second })
            arrivals.forEach { sdk -> (sdk.asksFor - offered.keys).sorted().forEach { add("${sdk.name}: nobody offers $it") } }
            offered.toSortedMap().filterValues { it.size > 1 }.forEach { (what, who) -> add("$what: offered by ${who.sorted().joinToString(" and ")}") }
            if (shell.release) arrivals.filter { it.snapshot }.forEach { add("${it.name}: a snapshot can't be released") }
        }
        return Clearance(versions, problems)
    }
}

# Four repositories in one folder

`net`, `pay`, `maps`, and `shell` are separate Gradle builds. They play four Git repositories of four teams.
`shelf` plays your Artifactory. It's created when you publish something.

    cd part-18-sdk/ch04-repos
    ./play.sh

The script works in a copy under `build/`, and shows three things:

1. The shell with the published versions.
2. A change in `pay`, tried in the shell without publishing anything (`-Plocal=pay`).
3. `pay` 1.1 needs `net` 2.0. `maps` was compiled against `net` 1.0. Everything compiles, and then the app crashes.

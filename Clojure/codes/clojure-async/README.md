# clojure-async

Leiningen
``` shell
$ lein version
Leiningen 2.13.1 on Java 17.0.20 Java HotSpot(TM) 64-Bit Server VM
$ lein new app clojure-async
Generating a project called clojure-async based on the 'app' template.
```

Windows env setup
```shell
> echo %PATH%
...;~\.sdkman\candidates\leiningen\2.13.1\bin;...
>echo %LEIN_HOME%
~\.sdkman\candidates\leiningen\2.13.1
> echo %LEIN_JAR%
~\.sdkman\candidates\leiningen\2.13.1\lib\leiningen-2.13.1-standalone.jar
```

Calva: Start a Project REPL and Connect (aka Jack-In)
```shell
⚡️ Starting the REPL ⚡️ using the below command line:
pushd d:\workspace\github\learning-lisp\Clojure\codes\clojure-async & cmd.exe /d /c lein update-in :dependencies conj [nrepl,"1.5.1"] -- update-in :plugins conj [cider/cider-nrepl,"0.58.0"] -- with-profile +uberjar repl :headless & popd

nREPL server started on port 9667 on host 127.0.0.1 - nrepl://127.0.0.1:9667
```

- [csp01_channels_and_go_blocks.clj](./src/clojure_async/csp01_channels_and_go_blocks.clj): channel and `go` block
- [csp02_multiple_channels_and_io.clj](./src/clojure_async/csp02_multiple_channels_and_io.clj): handle multiple channels and async io
- csp03_client_side_csp: see [../clojurescript-async.core/README.md](../clojurescript-async.core/README.md)


## Installation

Download from https://example.com/FIXME.

## Usage

FIXME: explanation

    $ java -jar clojure-async-0.1.0-standalone.jar [args]

## Options

FIXME: listing of options this app accepts.

## Examples

...

### Bugs

...

### Any Other Sections
### That You Think
### Might be Useful

## License

Copyright © 2026 FIXME

This program and the accompanying materials are made available under the
terms of the Eclipse Public License 2.0 which is available at
https://www.eclipse.org/legal/epl-2.0.

This Source Code may also be made available under the following Secondary
Licenses when the conditions for such availability set forth in the Eclipse
Public License, v. 2.0 are satisfied: GNU General Public License as published by
the Free Software Foundation, either version 2 of the License, or (at your
option) any later version, with the GNU Classpath Exception which is available
at https://www.gnu.org/software/classpath/license.html.

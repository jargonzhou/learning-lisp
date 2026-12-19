# clojurescript-async.core

```shell
$ lein new figwheel-main clojurescript-async.core
Generating fresh figwheel-main project.
  To get started:
  -->  Change into the 'clojurescript-async.core' directory
  -->  Start build with 'lein fig:build'
```

- [core.cljs](./src/clojurescript_async/core.cljs)
  - cljs.core.async
  - cljs.core.async.macros
  - Google Closure library
- [index.html](./resources/public/index.html)

## Overview

FIXME: Write a paragraph about the library/project and highlight its goals.

## Development

To get an interactive development environment run:

    lein fig:build
    lein trampoline fig:build # trampoline makes Leiningen write the launch command to a script, exit its own JVM, and launch your Figwheel Main JVM directly attached to your terminal

This will auto compile and send all changes to the browser without the
need to reload. After the compilation process is complete, you will
get a Browser Connected REPL. An easy way to try it is:

    (js/alert "Am I connected?")

and you should see an alert in the browser window.

To clean all compiled files:

	lein clean

To create a production build run:

	lein clean
	lein fig:min


## License

Copyright © 2018 FIXME

Distributed under the Eclipse Public License either version 1.0 or (at your option) any later version.

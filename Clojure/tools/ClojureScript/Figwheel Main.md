# Figwheel Main
* https://figwheel.org/
* https://github.com/bhauman/figwheel-main

> Figwheel Main builds your ClojureScript code and hot loads it as you are coding!

Features
- Live code reloading
- Supports Node.js
- Static file server
- Live CSS reloading
- Live JavaScript reloading
- Heads up display
- Descriptive Errors with Code Context
- Excellent Configuration Error Reporting
- ClojureScript REPL
- Robust connection
- Message broadcast
- Respects dependencies
- Won’t load code that is generating warnings

# figwheel-main-template
* https://github.com/bhauman/figwheel-main-template

> A template generator that will produce a minimal ClojureScript project that includes figwheel.main tooling.


```shell
# clj-new
clj -Tclj-new create :template figwheel-main :name yourname/hello-world :args '["+lein", "--react"]' # or --rum, --reagent or nothing

# lein
lein new figwheel-main hello-world.core -- +deps --react # or --rum, --reagent or nothing
```

Option
- framework options
```
 --react   which adds a minimal React/Sablono application in core.cljs
 --reagent which adds a minimal Reagent application in core.cljs
 --rum     which adds a minimal Rum application in core.cljs
```
- attribute options
```
 +npm-bundle  which sets up a build that utilizes npm modules
 +deps        which generates a deps.edn (a default when used with clj-new)
 +lein        which generates a project.clj (a default when used with lein)
 +bare-index  which generates an index without any annoyingly helpful content
```

# See Also

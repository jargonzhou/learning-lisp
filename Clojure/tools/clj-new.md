# clj-new
* https://github.com/seancorfield/clj-new

> Generate new projects from Leiningen or Boot templates, or clj-template projects, using just the clojure command-line installation of Clojure!

- Installation as a Tool
```shell
$ clojure -Ttools install-latest :lib com.github.seancorfield/clj-new :as clj-new

# create a new app:
clojure -Tclj-new app :name myname/myapp
# create a new library:
clojure -Tclj-new lib :name myname/mylib
# create a new template:
clojure -Tclj-new template :name myname/mytemplate
# create a new project from a public template:
clojure -Tclj-new create :template electron-app :name myname/myelectron-app
```
- Installation via deps.edn
```edn
; ~/.clojure/deps.edn or ~/.config/clojure/deps.edn

{:aliases
 {:clj-new {:extra-deps {com.github.seancorfield/clj-new {:mvn/version "1.3.415"}}
            :exec-fn clj-new/create
            :exec-args {:template "app"}}}}
```
```shell
# create a basic application
clojure -X:clj-new :name myname/myapp
cd myapp
clojure -M -m myname.myapp
```


# See Also

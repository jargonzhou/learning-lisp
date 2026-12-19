(defproject clojure-async "0.1.0-SNAPSHOT"
  :description "FIXME: write description"
  :url "https://example.com/FIXME"
  :license {:name "EPL-2.0 OR GPL-2.0-or-later WITH Classpath-exception-2.0"
            :url "https://www.eclipse.org/legal/epl-2.0/"}
  :dependencies [[org.clojure/clojure "1.12.8"],
                 ; async
                 [org.clojure/core.async "1.9.865"]
                 ; http-kit
                 [http-kit/http-kit "2.8.1"]
                 ; ROME, RSS and AtOM UtilitiEs For Java
                 [rome/rome "1.0"]]
  :main ^:skip-aot clojure-async.core
  :target-path "target/%s"
  :profiles {:uberjar {:aot :all
                       :jvm-opts ["-Dclojure.compiler.direct-linking=true"]}})

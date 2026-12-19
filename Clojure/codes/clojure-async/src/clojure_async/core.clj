(ns clojure-async.core
  (:gen-class))

(defn hello
  "Hello function."
  []
  (+ 1 2))

(defn -main
  "I don't do a whole lot ... yet."
  [& _args] 
  (println "Hello, World!"))

(comment
  (-main))

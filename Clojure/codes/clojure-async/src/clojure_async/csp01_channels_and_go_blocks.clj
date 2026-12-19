(ns clojure-async.csp01-channels-and-go-blocks
  (:require [clojure.core.async :as async :refer [chan thread
                                                  >!! <!!
                                                  >! <!
                                                  close!
                                                  onto-chan!!
                                                  dropping-buffer
                                                  sliding-buffer
                                                  go
                                                  go-loop
                                                  to-chan!!
                                                  map< filter<]]))

;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;
; Channels
;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;

; create new channel
(def c (chan))
;;=> #'clojure-async.csp01-channels-and-go-blocks/c
; read from channel
(thread (println  "Read:" (<!! c) "from c"))
;;=> #object[clojure.core.async.impl.channels.ManyToManyChannel 0x585a2ff3 "clojure.core.async.impl.channels.ManyToManyChannel@585a2ff3"]
; write to channel
(thread (>!! c "Hello, thread"))
;;=> #object[clojure.core.async.impl.channels.ManyToManyChannel 0x7ce6f607 "clojure.core.async.impl.channels.ManyToManyChannel@7ce6f607"]
; close channel
(close! c)
;;=> nil
(<!! c) ; read from a closed channel returns nil
;;=> nil
(<!! c)
;;=> nil

;;; buffering
(def bc (chan 5))
(>!! bc 0)
;;=> true
(>!! bc 1)
;;=> true
(close! bc)
;;=> nil
(<!! bc)
;;=> 0
(<!! bc)
;;=> 1
(<!! bc) ; read from an empty closed channel returns nil
;;=> nil

;;; closing channel

; write nil to channel is an error
;(>!! (chan) nil)
;;=> Execution error (IllegalArgumentException) at clojure.core.async.impl.channels.ManyToManyChannel/put_BANG_ (channels.clj:76).
;;   Can't put nil on channel
;;   

(def ch (chan 10))
;;=> #'clojure-async.csp01-channels-and-go-blocks/ch
; write all into channel
(onto-chan!! ch (range 0 10))
;;=> #object[clojure.core.async.impl.channels.ManyToManyChannel 0x14a8fd83 "clojure.core.async.impl.channels.ManyToManyChannel@14a8fd83"]
; read all from channel
(<!! (async/into [] ch))
;;=> [0 1 2 3 4 5 6 7 8 9]

;;; full buffer strategies
;;; dropping buffer
(def dc (chan (dropping-buffer 5)))
(onto-chan!! dc (range 0 10))
;;=> #object[clojure.core.async.impl.channels.ManyToManyChannel 0x662beff6 "clojure.core.async.impl.channels.ManyToManyChannel@662beff6"]
(<!! (async/into [] dc))
;;=> [0 1 2 3 4]
(close! dc)
;;=> nil
;;; sliding buffer
(def sc (chan (sliding-buffer 5)))
(onto-chan!! sc (range 0 10))
;;=> #object[clojure.core.async.impl.channels.ManyToManyChannel 0x232e68e5 "clojure.core.async.impl.channels.ManyToManyChannel@232e68e5"]
(<!! (async/into [] sc))
;;=> [5 6 7 8 9]
(close! sc)

;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;
; Go Blocks
;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;
;;; parking
(def ch (chan))
(go (let [x (<! ch)
          y (<! ch)]
      (println "Sum: " (+ x y))))
;;=> #object[clojure.core.async.impl.channels.ManyToManyChannel 0x7258345c "clojure.core.async.impl.channels.ManyToManyChannel@7258345c"]

(>!! ch 3)
;;=> true
(>!! ch 4)
;;=> true
;;;Sum:  7
(close! ch)

; go return a channel
(defn go-add [x y]
  (<!! (nth
        (iterate #(go (inc (<! %))) (go x))
        y)))
;;=> #'clojure-async.csp01-channels-and-go-blocks/go-add

(time (go-add 10 1000))
;;=> 1010
;;;"Elapsed time: 36.0284 msecs"

;;; operations over channel
(defn map-chan [f c]
  (let [to (chan)]
    (go-loop []
      (if-let [x (<! c)]
        (do
          (>! to (f x))
          (recur))
        (close! to)))
    to))
;;=> #'clojure-async.csp01-channels-and-go-blocks/map-chan
(def ch (chan))
;;=> #'clojure-async.csp01-channels-and-go-blocks/ch
(def mapped (map-chan (partial * 2) ch))
;;=> #'clojure-async.csp01-channels-and-go-blocks/mapped
(onto-chan!! ch (range 0 10))
;;=> #object[clojure.core.async.impl.channels.ManyToManyChannel 0x644c4eda "clojure.core.async.impl.channels.ManyToManyChannel@644c4eda"]
(<!! (async/into [] mapped))
;;=> [0 2 4 6 8 10 12 14 16 18]
(close! ch)
;;=> nil

(let [ch (to-chan!! (range 0 10))]
  (<!! (async/into [] (map< (partial * 2) (filter< even? ch)))))
;;=> [0 4 8 12 16]

(def xform
  (comp
   (filter even?)
   (map #(* % 2))))
;;=> #'clojure-async.csp01-channels-and-go-blocks/xform
(def ch (chan 10 xform))
;;=> #'clojure-async.csp01-channels-and-go-blocks/ch
(onto-chan!! ch (range 0 10))
;;=> #object[clojure.core.async.impl.channels.ManyToManyChannel 0x631ead5a "clojure.core.async.impl.channels.ManyToManyChannel@631ead5a"]
(<!! (async/into [] ch))
;;=> [0 4 8 12 16]
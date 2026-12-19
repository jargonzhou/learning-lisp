(ns clojure-async.csp02-multiple-channels-and-io
  (:require [clojure.core.async :as async :refer [chan
                                                  go-loop
                                                  alt!
                                                  >!!
                                                  <!!
                                                  timeout
                                                  go
                                                  to-chan!!
                                                  <! >!
                                                  remove<
                                                  close!
                                                  alt!!
                                                  put!]]
            [org.httpkit.client :as httpc]))

;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;
; Multiple Channels
;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;
(def ch1 (chan))
;;=> #'clojure-async.csp02-multiple-channels-and-io/ch1
(def ch2 (chan))
;;=> #'clojure-async.csp02-multiple-channels-and-io/ch2
(go-loop []
  (alt!
    ch1 ([x] (println "Read" x "from channel 1"))
    ch2 ([x] (println "Twice" x "is" (* x 2))))
  (recur))
;;=> #object[clojure.core.async.impl.channels.ManyToManyChannel 0x31ba289b "clojure.core.async.impl.channels.ManyToManyChannel@31ba289b"]
(>!! ch1 "foo")
;;=> true
;;;Read foo from channel 1
(>!! ch2 21)
;;=> true
;;;Twice 21 is 42

;;; timeout
(time (<!! (timeout 1000)))
;;=> nil
;;;"Elapsed time: 1004.4164 msecs"
(def ch (chan))
;;=> #'clojure-async.csp02-multiple-channels-and-io/ch
(let [t (timeout 1000)]
  (go (alt!
        ch ([x] (println "Read" x "from channel"))
        t (println "Timed out"))))
;;=> #object[clojure.core.async.impl.channels.ManyToManyChannel 0x66491349 "clojure.core.async.impl.channels.ManyToManyChannel@66491349"]
;;;Timed out

; reified timeout
(defn factor? [x y]
  (zero? (mod y x)))

(defn get-primes []
  (let [primes (chan)
        numbers (to-chan!! (iterate inc 2))]
    (go-loop [ch numbers]
      (if-let [prime (<! ch)]
        (do
          (>! primes prime)
          (recur (remove< (partial factor? prime) ch)))
        (close! primes)))
    primes))
;;=> #'clojure-async.csp02-multiple-channels-and-io/get-primes


(let [primes (get-primes)
      limit (timeout 100)]
  (loop []
    (alt!! :priority true ;;; eval clauses in order
           limit nil
           primes ([prime] (println prime) (recur)))))
;;=> nil

;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;
; Asynchronous Polling
;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;
(defmacro poll [interval & body]
  `(let [seconds# (* ~interval 1000)]
     (go (while true
           (do ~@body)
           (<! (timeout seconds#))))))
;;=> #'clojure-async.csp02-multiple-channels-and-io/poll
(def ch (to-chan!! (iterate inc 0)))
;;=> #'clojure-async.csp02-multiple-channels-and-io/ch
;; (poll 3
;;       (println "Polling at:" (System/currentTimeMillis))
;;       (println (<! ch)))
;;=> #object[clojure.core.async.impl.channels.ManyToManyChannel 0x18148cc2 "clojure.core.async.impl.channels.ManyToManyChannel@18148cc2"]
;; Polling at: 1797246098549
;; 1
;; Polling at: 1797246101564
;; 2
;; Polling at: 1797246104574
;; 3
;; Polling at: 1797246107586
;; 4
(close! ch)
;;=> nil

;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;
; Asynchronous IO
;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;
;;; http-kit
;;; from callbacks to channels
(httpc/get "https://paulbutcher.com/" 
           (fn [resp] 
             (let [url (get-in resp [:opts :url])
                   status (:status resp)]
               (println "Fetched:" url "with status:" status))))
;;=> #<client$deadlock_guard$reify__349@53b3a75c: :not-delivered>
;;;Fetched: https://paulbutcher.com/ with status: 200

;;; more on word_count
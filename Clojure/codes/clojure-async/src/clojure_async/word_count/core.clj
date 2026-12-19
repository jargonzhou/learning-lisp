;---
; Excerpted from "Seven Concurrency Models in Seven Weeks",
; published by The Pragmatic Bookshelf.
; Copyrights apply to this code. It may not be used to create training material, 
; courses, books, articles, and the like. Contact us if you are in doubt.
; We make no guarantees that this code is fit for any purpose. 
; Visit http://www.pragmaticprogrammer.com/titles/pb7con for more book information.
;---
(ns clojure-async.word-count.core
  (:require [clojure.core.async :as async
             :refer :all
             :exclude [map into reduce merge partition partition-by take transduce]]
            [clojure.java.io :as io]
            [clojure-async.word-count.feed :refer [new-links]]
            [clojure-async.word-count.http :refer [http-get]]
            [clojure-async.word-count.words :refer [get-words]]))

(defn get-counts
  "Create a channel.
   In go block: loop read `urls` channel, GET url connent, write content size into the channel.
   Return the channel."
  [urls]
  (let [counts (chan)]
    (go (while true
          (let [url (<! urls)]
            (when-let [response (<! (http-get url))]
              (let [c (count (get-words (:body response)))]
                ; content: [url, resp's word count]
                (>! counts [url c]))))))
    counts))

(defn -main [feeds-file]
  ;;; read from file to get seed urls
  (with-open [rdr (io/reader feeds-file)]
    (let [feed-urls (line-seq rdr)
          article-urls (doall (map new-links feed-urls))
          article-counts (doall (map get-counts article-urls))
          counts (async/merge article-counts)]
      (while true
        ; output 
        (println (<!! counts))))))
  
(System/getProperty "user.dir")
;;=> "d:\\workspace\\github\\learning-lisp\\Clojure\\codes\\clojure-async"

;(-main "feeds")
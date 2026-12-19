;---
; Excerpted from "Seven Concurrency Models in Seven Weeks",
; published by The Pragmatic Bookshelf.
; Copyrights apply to this code. It may not be used to create training material, 
; courses, books, articles, and the like. Contact us if you are in doubt.
; We make no guarantees that this code is fit for any purpose. 
; Visit http://www.pragmaticprogrammer.com/titles/pb7con for more book information.
;---
(ns clojure-async.word-count.feed
  (:require [clojure.core.async :as async
             :refer :all 
             :exclude [map into reduce merge partition partition-by take transduce]]
            [clojure.java.io :as io]
            [clojure-async.word-count.polling :refer [poll]]
            [clojure-async.word-count.http :refer [http-get]])
  (:import [com.sun.syndication.io XmlReader SyndFeedInput]))

(def poll-interval 60)

(defn get-links [feed]
  (map #(.getLink %) (.getEntries feed)))

(defn parse-feed [body]
  (let [reader (XmlReader. (io/input-stream (.getBytes body)))]
    (.build (SyndFeedInput.) reader)))

; Simple-minded feed-polling function
; WARNING: Don't use in production (use conditional get instead)

(defn poll-feed 
  "Create a channel.
   In polling loop: GET `url`, parse response, then extract links in response, send to the channel.
   Return the channel."
  [url]
  (let [ch (chan)]
    (poll poll-interval
      (when-let [response (<! (http-get url))]
        (let [feed (parse-feed (:body response))]
          (onto-chan! ch (get-links feed) false))))
    ch))

(defn new-links 
  "Read seed url channel.
   In go block: if found new links, send to channel.
   Return the channel."
  [url]
  (let [in (poll-feed url)
        out (chan)]
    (go-loop [links #{}]
      (let [link (<! in)]
        (if (contains? links link)
          (recur links)
          (do
            (>! out link)
            (recur (conj links link))))))
    out))

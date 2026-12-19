(ns ^:figwheel-hooks clojurescript-async.core
  (:require
   ; Google Closure library
   [goog.dom :as gdom]
   ; graphics
   [goog.graphics :as graphics]
   ; stroke
   [goog.graphics.Stroke]
   ; events
   [goog.events :as events]
   ; async
   [cljs.core.async :refer [<! timeout chan put!]])
  (:require-macros [cljs.core.async.macros :refer [go]])
  (:import [goog.graphics Stroke]))

(println "This text is printed from src/clojurescript_async/core.cljs. Go ahead and edit it and see reloading in action.")

(defn multiply [a b] (* a b))

;; define your app data so that it doesn't get over-written on reload
(defonce app-state (atom {:text "Hello world!"}))

(defn get-app-element []
  (gdom/getElement "app"))

;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;
; client side CSP
;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;
(defn output [elem message]
  (gdom/append elem message (gdom/createDom "br")))

(defn start-content []
  (let [content (gdom/getElement "content")]
    (go
      (while true
        (<! (timeout 1000))
        (output content "Hello from task 1")))
    (go
      (while true
        (<! (timeout 1500))
        (output content "Hello from task 2")))))

; JavaScript window.onload
;(set! (.-onload js/window) start-content)

;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;
; handling events
;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;
(defn create-graphics [elem]
  (doto (graphics/createGraphics "100%" "100%")
    (.render elem)))

(def stroke (Stroke. 1 "#ff0000"))

(defn shrinking-circle [graph x y]
  (go
    (let [circle (.drawCircle graph x y 100 stroke nil)]
      (loop [r 100]
        (<! (timeout 25))
        (.setRadius circle r r)
        (when (> r 0)
          (recur (dec r))))
      (.dispose circle))))

(defn get-events [elem event-type]
  (let [ch (chan)]
    ; register event handler: put to channel
    (events/listen elem event-type
                   #(put! ch %))
    ; return channel
    ch))

(defn start-canvas []
  (let [canvas (gdom/getElement "canvas")
        graphics (create-graphics canvas)
        ; event handler result channel
        clicks (get-events canvas "click")]
    (go (while true
          (let [click (<! clicks)
                x (.-offsetX click)
                y (.-offsetY click)]
            (shrinking-circle graphics x y))))))

; JavaScript window.onload
;(set! (.-onload js/window) start-canvas)

;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;
; wizard
;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;

(defn show [elem]
  (set! (.. elem -style -display) "block"))
(defn hide [elem]
  (set! (.. elem -style -display) "none"))
(defn set-value [elem value]
  (set! (.-value elem) value))

(defn start-wizard []
  (go
    (let [wizard (gdom/getElement "wizard")
          step1 (gdom/getElement "step1")
          step2 (gdom/getElement "step2")
          step3 (gdom/getElement "step3")
          next-button (gdom/getElement "next")
          next-clicks (get-events next-button "click")]
      (show step1)
      (<! next-clicks)
      (hide step1)
      (show step2)
      (<! next-clicks)
      (set-value next-button "Finish")
      (hide step2)
      (show step3)
      (<! next-clicks)
      (.submit wizard))))

(set! (.-onload js/window) start-wizard)

;; specify reload hook with ^:after-load metadata
(defn ^:after-load on-reload []
  ;; optionally touch your app-state to force rerendering depending on
  ;; your application
  ;; (swap! app-state update-in [:__figwheel_counter] inc)
  )

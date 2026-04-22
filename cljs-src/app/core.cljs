(ns app.core
  (:require [uix.core :refer [$]]
            ["@inertiajs/react" :refer [createInertiaApp]]
            ["react-dom/client" :refer [createRoot]]
            [app.pages :as pages]
            [app.repl :as repl]))

(defn resolve-page [name]
  (case name
    "ComputerGraphics" pages/computer-graphics
    "Hardware" pages/hardware
    "DesignStudio" pages/design-studio
    pages/computer-graphics))

(defn mount-app []
  (createInertiaApp
    #js {:resolve (fn [name] (resolve-page name))
         :setup (fn [^js props]
                  (let [el (.-el props)
                        App (.-App props)
                        page-props (.-props props)
                        root (createRoot el)]
                    (.render root ($ App page-props))))}))

(defn ^:dev/after-load start []
  (mount-app))

(defn init []
  (start))

(ns app.repl
  "Lisp-powered REPL for live browser manipulation.

   The Clojure way: everything is data. UI is just vectors and maps.
   Learn by evaluating forms in the REPL.

   Connect: bun cljs-repl"
  (:require [uix.core :refer [defui $]]
            [clojure.string :as str]))

;; ─── Philosophy: UI is Data ────────────────────────────────────────────────
;;
;; In UIx/ClojureScript, a component is not a class or template.
;; It's a FUNCTION that returns DATA.
;;
;;   ($ :h1 {:class-name "big"} "Hello")
;;
;; is just a function call that produces:
;;   a React element with tag "h1", props {:class-name "big"}, child "Hello"
;;
;; Nesting is just composition of function calls:
;;   ($ :div {} ($ :h1 {} "Title"))
;;
;; Think: "I am building a tree by nesting function calls."

;; ─── 1. Inspect What's Mounted ─────────────────────────────────────────────

(defn inspect-page
  "Show the current Inertia page data embedded in the DOM.
   The page is just a map with keys :component, :props, :url."
  []
  (let [app-el (.getElementById js/document "app")
        page-data (when app-el (.-dataset.page app-el))]
    (if page-data
      (let [page (js->clj (js/JSON.parse page-data) :keywordize-keys true)]
        (js/console.log "📄 Current page as Clojure data:" (clj->js page))
        page)
      (js/console.warn "❌ No #app element found."))))

(defn current-component
  "Returns the name of the currently mounted Inertia component."
  []
  (:component (inspect-page)))

(defn dom-tree
  "Print the DOM tree structure as nested vectors — the Lisp way to see HTML.
   Example: [:div [:h1 \"Text\"]]"
  ([] (dom-tree (.-body js/document) 0))
  ([el depth]
   (let [tag (.-tagName el)
         children (array-seq (.-children el))]
     (if (seq children)
       (into [(keyword (str/lower-case tag))]
             (map #(dom-tree % (inc depth)) children))
       [(keyword (str/lower-case tag)) (or (.-textContent el) "")]))))

;; ─── 2. Live DOM Manipulation (The Lisp Way) ──────────────────────────────
;;
;; Instead of querySelector + setAttribute imperatively,
;; we use Clojure's sequence operations and persistent data structures.

(defn query-all
  "Return all DOM elements matching a CSS selector as a Clojure vector.
   Example: (query-all \"h1\") → [{element} {element}]"
  [selector]
  (vec (.querySelectorAll js/document selector)))

(defn query-one
  "Return the first DOM element matching a CSS selector.
   Example: (query-one \"h1\") → {element}"
  [selector]
  (.querySelector js/document selector))

(defn set-text!
  "Set textContent of element(s). Accepts one element or a collection.
   Example: (set-text! (query-one \"h1\") \"New Title\")"
  [el text]
  (if (sequential? el)
    (doseq [e el] (set! (.-textContent e) text))
    (set! (.-textContent el) text))
  text)

(defn set-attr!
  "Set an attribute using keyword keys (the Clojure way).
   Example: (set-attr! (query-one \"h1\") :style \"color: red;\")"
  [el attr value]
  (.setAttribute el (name attr) value))

(defn remove-attr!
  "Remove an attribute by keyword.
   Example: (remove-attr! (query-one \"h1\") :class)"
  [el attr]
  (.removeAttribute el (name attr)))

(defn add-class!
  "Add a CSS class using Clojure keyword syntax.
   Example: (add-class! (query-one \"h1\") :text-red-500)"
  [el class-kw]
  (.. el -classList (add (name class-kw))))

(defn remove-class!
  "Remove a CSS class.
   Example: (remove-class! (query-one \"h1\") :text-red-500)"
  [el class-kw]
  (.. el -classList (remove (name class-kw))))

;; ─── 3. Building Elements from Data ────────────────────────────────────────
;;
;; The core idea: build a description as data, then realize it in the DOM.

(defn create-el
  "Create a DOM element from a map of specifications.
   This is the Lisp way: describe what you want as data first.

   Example:
     (create-el {:tag :h2
                 :class [:text-xl :text-slate-300 :mt-4]
                 :text \"Subtitle\"})
   → <h2 class=\"text-xl text-slate-300 mt-4\">Subtitle</h2>"
  [{:keys [tag class text attrs children]}]
  (let [el (.createElement js/document (name tag))]
    (when class
      (set! (.-className el)
            (if (sequential? class)
              (clojure.string/join " " (map name class))
              (name class))))
    (when text
      (set! (.-textContent el) text))
    (when attrs
      (doseq [[k v] attrs]
        (.setAttribute el (name k) v)))
    (when children
      (doseq [child children]
        (.appendChild el (if (string? child)
                           (.createTextNode js/document child)
                           (create-el child)))))
    el))

(defn append-to!
  "Append element(s) to a parent. Parent can be an element or selector string.
   Returns the parent for chaining (thread-first friendly)."
  [parent el-or-els]
  (let [parent-el (if (string? parent)
                    (query-one parent)
                    parent)]
    (if (sequential? el-or-els)
      (doseq [el el-or-els] (.appendChild parent-el el))
      (.appendChild parent-el el-or-els))
    parent-el))

(defn prepend-to!
  "Prepend element(s) to a parent (insert before first child).
   Returns the parent."
  [parent el-or-els]
  (let [parent-el (if (string? parent)
                    (query-one parent)
                    parent)
        first-child (.-firstChild parent-el)]
    (if (sequential? el-or-els)
      (doseq [el el-or-els]
        (.insertBefore parent-el el first-child))
      (.insertBefore parent-el el-or-els first-child))
    parent-el))

;; ─── 4. Higher-Order Helpers ───────────────────────────────────────────────
;;
;; Functions that return functions — the essence of functional programming.

(defn with-classes
  "Returns a function that wraps an element creation with extra classes.
   (def bold-red (with-classes [:font-bold :text-red-500]))
   (bold-red :span \"Warning!\")"
  [classes]
  (fn [tag text]
    (create-el {:tag tag :class classes :text text})))

(defn map-over
  "Map a function over a collection and append all results to a parent.
   Example:
     (map-over \"#app\"
               [{:title \"A\"} {:title \"B\"}]
               (fn [item]
                 (create-el {:tag :p :text (:title item)})))"
  [parent coll f]
  (append-to! parent (mapv f coll)))

;; ─── 5. Page-Aware Helpers ─────────────────────────────────────────────────

(defn edit-text
  "Live-edit the h1 text of the current page.
   Example: (repl/edit-text \"New Title\")"
  [new-text]
  (let [el (query-one "h1")]
    (if el
      (do (set-text! el new-text)
          (js/console.log "✅ h1 changed to:" new-text))
      (js/console.warn "❌ No h1 found."))))

(defn add-element
  "Create and append an element to the page body.
   Spec is a map: {:tag :div :class [:foo] :text \"hello\"}
   Example:
     (repl/add-element {:tag :h2
                        :class [:text-2xl :text-slate-300]
                        :text \"Subtitle\"})"
  [spec]
  (let [el (create-el spec)]
    (append-to! "#app" el)
    (js/console.log "✅ Added" (name (:tag spec)) "-" (:text spec))
    el))

(defn clear-body!
  "Remove all children from the app root. Use with caution!"
  []
  (let [app (query-one "#app")]
    (set! (.-innerHTML app) "")
    (js/console.log "🧹 Cleared #app")))

;; ─── 6. Learning Helpers ───────────────────────────────────────────────────

(defn which-files
  "Print project structure."
  []
  (js/console.log "📁 Project structure (as nested data):")
  (js/console.log (clj->js
    {:cljs-src
     {:app
      {:core.cljs "Inertia bootstrap"
       :pages.cljs "The 3 page components (EDIT THIS)"
       :repl.cljs "These REPL helpers"}}
     :app
     {:controllers {:pages_controller.rb "Rails routes to components"}
      :views {:layouts {:application.html.erb "HTML shell with #app div"}}}
     :config {:routes.rb "URL routes"
              :shadow-cljs.edn "Build config"}})))

(defn explain-form
  "Explain a UIx form in plain English.
   Example: (repl/explain-form '($ :h1 {:class-name \"big\"} \"Hello\"))"
  [form]
  (js/console.log "Form:" (pr-str form))
  (js/console.log "  → Create a React element")
  (js/console.log "  → Tag:    " (second form))
  (js/console.log "  → Props:  " (nth form 2 nil))
  (js/console.log "  → Children:" (drop 3 form)))

(defn help
  "Show available REPL helpers."
  []
  (js/console.log "🧠 Lisp REPL — UI is Data")
  (js/console.log "")
  (js/console.log "INSPECT:")
  (js/console.log "  (repl/inspect-page)          → page data as a Clojure map")
  (js/console.log "  (repl/current-component)     → current page name")
  (js/console.log "  (repl/query-all \"h1\")       → all h1 elements as a vector")
  (js/console.log "  (repl/query-one \"h1\")       → first h1 element")
  (js/console.log "")
  (js/console.log "EDIT (live, ephemeral):")
  (js/console.log "  (repl/edit-text \"New Title\")")
  (js/console.log "  (repl/set-text! (repl/query-one \"h1\") \"New\")")
  (js/console.log "  (repl/add-class! (repl/query-one \"h1\") :text-red-500)")
  (js/console.log "")
  (js/console.log "BUILD FROM DATA (the Lisp way):")
  (js/console.log "  (repl/create-el {:tag :h2 :class [:text-xl] :text \"Hi\"})")
  (js/console.log "  (repl/append-to! \"#app\" (repl/create-el {...}))")
  (js/console.log "")
  (js/console.log "PERMANENT EDITS:")
  (js/console.log "  bun ask 'edit computer graphics text to \"...\"'")
  (js/console.log "  bun ask 'add h2 with text \"...\" to hardware'"))

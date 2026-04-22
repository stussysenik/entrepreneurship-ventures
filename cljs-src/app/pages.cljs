(ns app.pages
  (:require [uix.core :refer [defui $]]
            ["@inertiajs/react" :refer [Link]]))

(defui nav []
  ($ :nav {:class-name "fixed top-0 left-0 right-0 z-50 bg-black/30 backdrop-blur-md border-b border-white/10"}
    ($ :div {:class-name "max-w-5xl mx-auto px-6 py-4 flex items-center justify-between"}
      ($ :div {:class-name "text-xl font-bold tracking-tight text-white"}
        "Ventures")
      ($ :div {:class-name "flex items-center gap-6"}
        ($ Link {:href "/" :class-name "text-sm font-medium text-white/70 hover:text-white transition-colors"}
          "Graphics")
        ($ Link {:href "/hardware" :class-name "text-sm font-medium text-white/70 hover:text-white transition-colors"}
          "Hardware")
        ($ Link {:href "/design-studio" :class-name "text-sm font-medium text-white/70 hover:text-white transition-colors"}
          "Design")))))

(defui computer-graphics []
  ($ :div {:class-name "min-h-screen bg-gradient-to-br from-slate-900 via-purple-900 to-slate-900 text-white"}
    ($ nav)
    ($ :div {:class-name "flex flex-col items-center justify-center min-h-screen p-8"}
      ($ :div {:class-name "max-w-2xl text-center space-y-6"}
        ($ :h1 {:class-name "text-5xl md:text-7xl font-extrabold tracking-tight bg-clip-text text-transparent bg-gradient-to-r from-cyan-400 to-purple-400"}
          "Computer Graphics Company")
        ($ :p {:class-name "text-lg md:text-xl text-slate-300"}
          "Pioneering the future of visual computing, real-time rendering, and digital artistry.")))))

(defui hardware []
  ($ :div {:class-name "min-h-screen bg-gradient-to-br from-zinc-900 via-emerald-950 to-zinc-900 text-white"}
    ($ nav)
    ($ :div {:class-name "flex flex-col items-center justify-center min-h-screen p-8"}
      ($ :div {:class-name "max-w-2xl text-center space-y-6"}
        ($ :h1 {:class-name "text-5xl md:text-7xl font-extrabold tracking-tight bg-clip-text text-transparent bg-gradient-to-r from-emerald-400 to-cyan-400"}
          "Hardware Company")
        ($ :p {:class-name "text-lg md:text-xl text-slate-300"}
          "Building the silicon and systems that power the next generation of technology.")))))

(defui design-studio []
  ($ :div {:class-name "min-h-screen bg-gradient-to-br from-rose-950 via-orange-950 to-rose-950 text-white"}
    ($ nav)
    ($ :div {:class-name "flex flex-col items-center justify-center min-h-screen p-8"}
      ($ :div {:class-name "max-w-2xl text-center space-y-6"}
        ($ :h1 {:class-name "text-5xl md:text-7xl font-extrabold tracking-tight bg-clip-text text-transparent bg-gradient-to-r from-rose-400 to-orange-400"}
          "Design Boutique Studio Agency")
        ($ :p {:class-name "text-lg md:text-xl text-slate-300"}
          "Crafting bold identities, immersive experiences, and timeless visual narratives.")))))

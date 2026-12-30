(function () {
  "use strict";

  var root = document.documentElement;
  var toggle = document.getElementById("lang-toggle");
  var metaDescription = document.querySelector('meta[name="description"]');
  var ogTitle = document.querySelector('meta[property="og:title"]');
  var ogDescription = document.querySelector('meta[property="og:description"]');

  var copy = {
    sv: {
      title: "Kubikora – by SOJO | Originellt pusselspel",
      description:
        "Kubikora är ett originellt pusselspel med fallande glaspärlor, tio nivåer och fem banor. Spela i webbläsaren eller ladda ner för Android, Windows, macOS och Linux.",
      ogTitle: "Kubikora – by SOJO",
      ogDescription:
        "Ett originellt pusselspel med fallande glaspärlor, tio nivåer och fem banor – för webb, Android, Windows, macOS och Linux.",
    },
    en: {
      title: "Kubikora – by SOJO | Original puzzle game",
      description:
        "Kubikora is an original falling-block puzzle game with ten levels and five arenas. Play in your browser or download for Android, Windows, macOS and Linux.",
      ogTitle: "Kubikora – by SOJO",
      ogDescription:
        "An original falling-block puzzle game with ten levels and five arenas – for web, Android, Windows, macOS and Linux.",
    },
  };

  function applyLanguage(lang) {
    var next = lang === "en" ? "en" : "sv";
    root.dataset.lang = next;
    root.lang = next;

    if (toggle) {
      toggle.textContent = next === "sv" ? "English" : "Svenska";
      toggle.lang = next === "sv" ? "en" : "sv";
      toggle.setAttribute(
        "aria-label",
        next === "sv" ? "Switch to English" : "Byt till svenska"
      );
    }

    document.title = copy[next].title;
    if (metaDescription) metaDescription.setAttribute("content", copy[next].description);
    if (ogTitle) ogTitle.setAttribute("content", copy[next].ogTitle);
    if (ogDescription) ogDescription.setAttribute("content", copy[next].ogDescription);

    try {
      localStorage.setItem("kubikora-landing-lang", next);
    } catch (error) {
      /* localStorage may be unavailable in private/file mode. */
    }
  }

  function initialLanguage() {
    try {
      var saved = localStorage.getItem("kubikora-landing-lang");
      if (saved === "sv" || saved === "en") return saved;
    } catch (error) {
      /* Ignore and fall back to browser language. */
    }
    var language = (navigator.language || "sv").toLowerCase();
    return language.indexOf("sv") === 0 ? "sv" : "en";
  }

  applyLanguage(initialLanguage());

  if (toggle) {
    toggle.addEventListener("click", function () {
      applyLanguage(root.dataset.lang === "sv" ? "en" : "sv");
    });
  }
})();

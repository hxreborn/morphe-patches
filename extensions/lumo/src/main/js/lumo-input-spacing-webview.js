(function () {
  var styleId = "hx-input-spacing";
  if (location.pathname.indexOf("/guest") === 0 || document.getElementById(styleId)) return;
  var styleElement = document.createElement("style");
  styleElement.id = styleId;
  styleElement.textContent = "[style*=\"visibility: hidden\"] textarea{max-height:calc(1lh + 0.5rem) !important;}" +
    "[style*=\"visibility: hidden\"] .composer-toolbar{max-height:3rem !important;}" +
    ".lumo-chat-container:has([style*=\"visibility: hidden\"] textarea){padding-bottom:0 !important;}";
  (document.head || document.documentElement).appendChild(styleElement);
})();

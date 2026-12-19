# Fiche Play Store « harnessdroid » — textes à copier-coller

Langue par défaut de la fiche : anglais (l'app est intégralement en anglais).
Pour ajouter le français ensuite : bouton « Importez des traductions avec l'IA » en haut de la console.

---

## Nom de l'application (max 30 caractères)

```
Tree4Five Harness
```

17 caractères. C'est le nom affiché dans la barre de titre de l'app et visible
sur toutes les captures — le plus sûr pour la règle de cohérence des métadonnées.
Alternative courte : `Harness Droid` (14 caractères).

---

## Brève description (max 80 caractères)

```
On-device AI agent that runs tools, launches apps, and answers offline.
```

71 caractères.
Alternative : `Your on-device AI agent: local LLM, real tools, private by design.` (67)

---

## Description complète (max 4000 caractères)

```
Harness Droid is an AI agent that runs on your Android phone or tablet. It turns plain-language requests into real actions: it inspects your device, discovers installed apps, executes Android intents, and reports every step live in the chat. No cloud account, no copy-pasting — just ask.

HOW IT WORKS
• Type a request such as "What is the OS info of this device?", "Launch the Gmail app", or "Write a Python program listing the first 20 primes".
• The agent plans its work and calls the right tools one by one; you watch each call and result appear in the conversation.
• Not sure what you meant? The agent asks you a clarification question right inside the app, waits up to 2 minutes for your answer, and falls back safely if you are away.
• Review everything afterwards in the Execution Plan view and the System Log.

KEY FEATURES
• Real tool execution — get device OS info, list installed apps, find apps that match an intent, launch apps by name, send standard Android intents (open a URL, send an email, dial a number), and run skill agent commands.
• Built-in Python engine — ask for a Python program and the agent writes it, runs it in a sandboxed on-device MicroPython VM, and brings the output back into the chat; saved plans rerun later, and scheduled Python services keep running between tasks.
• Human-in-the-loop — the agent hands control back to you before using sensitive tools and whenever it needs a clarification; you approve or answer, and it continues.
• Local-first AI — prompts are answered by an on-device GGUF model served by the companion Tree4Five GGUF app, so your data stays on your device. Prefer a remote model? Plug any OpenAI-compatible API (URL, key, model name) in Settings.
• Long-term memory — tell the agent "Remember that I prefer concise answers" and it stores your preference as embeddings on the device, then recalls it in later tasks. Manage stored facts from the Memory panel.
• Embeddings-powered context — long task histories are compressed into vector embeddings instead of text summaries, injected back into the model's embedding space (with automatic fallback to the classic text path when the model or service does not support it).
• Goal & mission tracking — a standing goal and a live mission card carry long-running objectives across tasks: a slow-thinking pass consolidates progress after each task so the plan never loses the thread.
• Built for phones and tablets — a UI that scales from phones to 10-inch tablets.
• Full transparency — the Available Tools dialog shows exactly what the agent can do, and every user message, tool call, and result is kept in the session history.

WHO IT IS FOR
• Anyone who wants an assistant that acts on the device, not just chats.
• Privacy-minded users who prefer on-device models over cloud services.
• Developers exploring agent harnesses, Android intents, and app automation.

GETTING STARTED
1. Install the companion Tree4Five GGUF service app and load a local GGUF model.
2. Open Harness Droid, type a request, and watch the agent work.
3. Answer its questions when asked — or let the default behavior take over.

Requirements: Android 13+ recommended for the best on-device model performance. A local GGUF model (via the companion service) or any OpenAI-compatible endpoint is required for the agent to reason.
```

---

## Quoi coller dans quelle langue

- Si la **langue par défaut** de la fiche est l'anglais : colle les textes EN ci-dessus dans la
  fiche par défaut, puis ajoute le **français (fr-FR)** comme traduction avec les textes ci-dessous.
- Si la langue par défaut est le français : colle les textes FR ci-dessous dans la fiche par
  défaut, puis ajoute **English (en-US)** comme traduction avec les textes EN ci-dessus.
- Une langue laissée vide hérite automatiquement des textes de la langue par défaut.

---

## Textes ANGLAIS (en-US) — récapitulatif prêt à coller

### Nom de l'application (17/30)

```
Tree4Five Harness
```

### Brève description (71/80)

```
On-device AI agent that runs tools, launches apps, and answers offline.
```

### Description complète (2325/4000)

```
Harness Droid is an AI agent that runs on your Android phone or tablet. It turns plain-language requests into real actions: it inspects your device, discovers installed apps, executes Android intents, and reports every step live in the chat. No cloud account, no copy-pasting — just ask.

HOW IT WORKS
• Type a request such as "What is the OS info of this device?", "Launch the Gmail app", or "Write a Python program listing the first 20 primes".
• The agent plans its work and calls the right tools one by one; you watch each call and result appear in the conversation.
• Not sure what you meant? The agent asks you a clarification question right inside the app, waits up to 2 minutes for your answer, and falls back safely if you are away.
• Review everything afterwards in the Execution Plan view and the System Log.

KEY FEATURES
• Real tool execution — get device OS info, list installed apps, find apps that match an intent, launch apps by name, send standard Android intents (open a URL, send an email, dial a number), and run skill agent commands.
• Built-in Python engine — ask for a Python program and the agent writes it, runs it in a sandboxed on-device MicroPython VM, and brings the output back into the chat; saved plans rerun later, and scheduled Python services keep running between tasks.
• Human-in-the-loop — the agent hands control back to you before using sensitive tools and whenever it needs a clarification; you approve or answer, and it continues.
• Local-first AI — prompts are answered by an on-device GGUF model served by the companion Tree4Five GGUF app, so your data stays on your device. Prefer a remote model? Plug any OpenAI-compatible API (URL, key, model name) in Settings.
• Long-term memory — tell the agent "Remember that I prefer concise answers" and it stores your preference as embeddings on the device, then recalls it in later tasks. Manage stored facts from the Memory panel.
• Embeddings-powered context — long task histories are compressed into vector embeddings instead of text summaries, injected back into the model's embedding space (with automatic fallback to the classic text path when the model or service does not support it).
• Goal & mission tracking — a standing goal and a live mission card carry long-running objectives across tasks: a slow-thinking pass consolidates progress after each task so the plan never loses the thread.
• Built for phones and tablets — a UI that scales from phones to 10-inch tablets.
• Full transparency — the Available Tools dialog shows exactly what the agent can do, and every user message, tool call, and result is kept in the session history.

WHO IT IS FOR
• Anyone who wants an assistant that acts on the device, not just chats.
• Privacy-minded users who prefer on-device models over cloud services.
• Developers exploring agent harnesses, Android intents, and app automation.

GETTING STARTED
1. Install the companion Tree4Five GGUF service app and load a local GGUF model.
2. Open Harness Droid, type a request, and watch the agent work.
3. Answer its questions when asked — or let the default behavior take over.

Requirements: Android 13+ recommended for the best on-device model performance. A local GGUF model (via the companion service) or any OpenAI-compatible endpoint is required for the agent to reason.
```

---

## Textes FRANÇAIS (fr-FR) — traduction prête à coller

### Nom de l'application (17/30)

```
Tree4Five Harness
```

### Brève description

```
Agent IA local : exécute des outils, lance vos apps, répond hors ligne.
```

### Description complète

```
Harness Droid est un agent IA qui s'exécute sur votre téléphone ou votre tablette Android. Il transforme vos demandes en langage naturel en actions réelles : il analyse votre appareil, découvre les applications installées, exécute des intents Android et affiche chaque étape en direct dans la conversation. Aucun compte cloud, aucun copier-coller — il suffit de demander.

FONCTIONNEMENT
• Saisissez une demande telle que « Quelles sont les infos système de cet appareil ? », « Lance l'application Gmail » ou « Écris un programme Python qui liste les 20 premiers nombres premiers ».
• L'agent planifie son travail et appelle les bons outils un par un ; vous voyez chaque appel et chaque résultat apparaître dans la conversation.
• Un doute sur votre demande ? L'agent vous pose une question de clarification directement dans l'application, attend votre réponse jusqu'à 2 minutes, puis adopte un comportement de repli sûr si vous êtes absent.
• Tout est consultable ensuite dans la vue Plan d'exécution et le Journal système.

POINTS CLÉS
• Exécution réelle d'outils — infos système de l'appareil, liste des applications installées, recherche d'apps compatibles avec un intent, lancement d'applications par nom, envoi d'intents Android standards (ouvrir une URL, envoyer un e-mail, appeler un numéro) et commandes skill agent.
• Moteur Python intégré — demandez un programme Python : l'agent l'écrit, l'exécute dans une VM MicroPython bac à sable sur l'appareil et rapporte le résultat dans la conversation ; les plans enregistrés se relancent, et les services Python programmés continuent entre les tâches.
• Humain dans la boucle — l'agent vous redonne la main avant d'utiliser des outils sensibles et chaque fois qu'il a besoin d'une clarification ; vous approuvez ou répondez, et il continue.
• IA locale d'abord — vos requêtes sont traitées par un modèle GGUF embarqué servi par l'application compagne Tree4Five GGUF : vos données restent sur votre appareil. Vous préférez un modèle distant ? Branchez n'importe quelle API compatible OpenAI (URL, clé, nom de modèle) dans les paramètres.
• Mémoire long terme — dites « Retiens que je préfère les réponses concises » : l'agent enregistre votre préférence sous forme d'embeddings sur l'appareil et s'en souvient lors des tâches suivantes. Les faits mémorisés se gèrent depuis le panneau Mémoire.
• Contexte par embeddings — les historiques de tâches longs sont compressés en vecteurs d'embeddings plutôt qu'en résumés texte, puis réinjectés dans l'espace d'embeddings du modèle (avec repli automatique vers le chemin texte classique si le modèle ou le service ne le prend pas en charge).
• Suivi but & mission — un but permanent et une carte de mission vivante portent les objectifs longue durée d'une tâche à l'autre : une passe de réflexion lente consolide l'avancement après chaque tâche pour ne jamais perdre le fil.
• Conçu pour téléphones et tablettes — une interface qui s'adapte des téléphones aux tablettes 10 pouces.
• Transparence totale — la boîte de dialogue Outils disponibles montre exactement ce que l'agent peut faire, et chaque message, appel d'outil et résultat est conservé dans l'historique de session.

POUR QUI
• Toute personne qui veut un assistant qui agit sur l'appareil, et pas seulement qui discute.
• Les utilisateurs soucieux de leur confidentialité qui préfèrent les modèles locaux aux services cloud.
• Les développeurs qui explorent les harness d'agents, les intents Android et l'automatisation d'applications.

PREMIERS PAS
1. Installez l'application compagne Tree4Five GGUF et chargez un modèle GGUF local.
2. Ouvrez Harness Droid, saisissez une demande et regardez l'agent travailler.
3. Répondez à ses questions quand il en pose — ou laissez le comportement par défaut agir.

Configuration requise : Android 13+ recommandé pour de meilleures performances des modèles locaux. Un modèle GGUF local (via le service compagnon) ou un point de terminaison compatible OpenAI est nécessaire pour que l'agent puisse raisonner.
```

---

## Notes de version 1.2.18 (champ « What's new » / Actualités) — prêt à coller

### Anglais (en-US), 434 caractères (max 500)

```
New in 1.2.18:
• Python Code Mode: auto-generated tools.py bindings let the agent call device & MCP tools as Python functions (tools.<name>(...)) with search_tools and describe_tool.
• Heap-bounded larger tool payloads inside the Python VM and write protection for tools.py.
• Faster compact prompts for local 2048-context models, Python error-repair retries, and LLMProvider v2.4 AIDL support.
• Bug fixes and stability improvements.
```

### Français (fr-FR), 423 caractères (max 500)

```
Nouveautés 1.2.18 :
• Python Code Mode : module tools.py auto-généré pour appeler les outils appareil et MCP en Python (tools.<nom>(...)) avec recherche dynamique.
• Résultats d'outils plus larges (bornés par la heap) dans la VM Python et protection de tools.py.
• Prompts compacts plus rapides pour modèles locaux 2048 tokens, reprise sur erreur Python et support AIDL LLMProvider v2.4.
• Correctifs et gains de stabilité.
```

## Notes de version 1.2.17 (archivées)

Actualisées pour le bundle versionCode 26 : la version embarque aussi le mode
autonome (anneau fermé But & Mission) ajouté après la première préparation.

### Anglais (en-US), 430 caractères (max 500)

```
New in 1.2.17:
• Built-in Python engine: the agent writes and runs Python in a sandboxed on-device MicroPython VM; files persist and scheduled services keep running between tasks.
• Goal & mission memory: standing goals survive across tasks, and a new Autonomous mode chains missions back to back within safe budgets.
• New menu panels: Python (VM status, restart, wipe) and Goal & Mission.
• Bug fixes and stability improvements.
```

### Français (fr-FR), 463 caractères (max 500)

```
Nouveautés 1.2.17 :
• Moteur Python intégré : l'agent écrit et exécute du Python dans une VM MicroPython bac à sable sur l'appareil ; les fichiers persistent et les services programmés continuent entre les tâches.
• Mémoire but & mission : les buts survivent entre les tâches, et un nouveau mode autonome enchaîne les missions seules, dans des budgets sûrs.
• Nouveaux panneaux : Python (état VM, redémarrage) et But & Mission.
• Correctifs et gains de stabilité.
```

## Notes de version 1.2.3 (archivées)

```
New in 1.2.3:
• Context persists across requests: follow-up questions keep earlier results, tool outputs and plan details until you press Clear.
• Clear wipes the transcript, history vectors and embedder state in one tap; saved memories are kept.
• Verified end-to-end with local GGUF models and remote OpenAI-compatible endpoints on phone and tablet.
• Bug fixes and stability improvements.
```

### Français (fr-FR), 422 caractères (max 500)

```
Nouveautés 1.2.3 :
• Le contexte persiste entre les requêtes : les questions de suivi conservent les résultats et sorties d'outils précédents jusqu'à l'appui sur Effacer.
• Effacer purge transcript, vecteurs d'historique et état de l'embedder d'un seul appui ; les mémoires enregistrées sont conservées.
• Validé de bout en bout avec modèles GGUF locaux et endpoints compatibles OpenAI.
• Correctifs et gains de stabilité.
```

### Notes de version 1.2.2 (archivées)

```
New in 1.2.2:
• Reliable English replies: every agent prompt (planning, clarification questions, final answers) now tells the model to answer in English, so remote OpenAI-compatible models no longer drift to their own default language.
• Memory extraction and history summaries are in English too.
• Verified against remote Ollama endpoints.
• Bug fixes and stability improvements.
```

```
Nouveautés 1.2.2 :
• Réponses fiables en anglais : chaque prompt de l'agent (planification, questions de clarification, réponse finale) demande au modèle de répondre en anglais — les modèles distants compatibles OpenAI ne dérivent plus vers leur langue par défaut.
• Extraction mémoire et résumés d'historique également en anglais.
• Validé contre des endpoints Ollama distants.
• Correctifs et gains de stabilité.
```

### Notes de version 1.2.1 (archivées)

```
New in 1.2.1:
• Fresh start for every request: the previous request's transcript and history vectors are purged, so old context no longer leaks into new tasks.
• Memories you explicitly saved are kept.
• Fixed connections to local/remote OpenAI-compatible endpoints over plain http.
• Bug fixes and stability improvements.
```

### Notes de version 1.2.0 (archivées)

```
New in 1.2.0:
• Long-term memory: say "Remember that I prefer concise answers" — the agent stores your preferences on-device as embeddings and recalls them in later tasks. Manage facts from the new Memory panel.
• Embeddings-powered context: long task histories are compressed into vectors and reinjected into the model's embedding space, with automatic fallback to the text path.
• Works with Tree4Five GGUF 1.1.0+ (required for embeddings).
• Bug fixes and stability improvements.
```

---

## Récapitulatif des fichiers de ce dossier

| # | Fichier | Champ de la console | Format |
|---|---------|---------------------|--------|
| 1 | `1_icone_application_512x512.png` | Icône de l'application | 512×512, 175 Ko (max 1 Mo) |
| 2 | `2_image_presentation_1024x500.png` | Image de présentation | 1024×500, 90 Ko (max 15 Mo) |
| 3 | `3_capture_telephone_1_accueil_1080x1920.png` | Captures pour téléphone (1/5) | 1080×1920 (9:16) |
| 4 | `4_capture_telephone_2_tache_os_info_1080x1920.png` | Captures pour téléphone (2/5) | 1080×1920 (9:16) |
| 5 | `5_capture_telephone_3_session_agent_1080x1920.png` | Captures pour téléphone (3/5) | 1080×1920 (9:16) |
| 6 | `6_capture_telephone_4_outils_disponibles_1080x1920.png` | Captures pour téléphone (4/5) | 1080×1920 (9:16) |
| 7 | `7_capture_telephone_5_plan_execution_1080x1920.png` | Captures pour téléphone (5/5) | 1080×1920 (9:16) |
| 8 | `8_capture_tablette_1_accueil_1600x2844.png` | Éléments pour tablette (1/5) | 1600×2844 (9:16) |
| 9 | `9_capture_tablette_2_tache_os_info_1600x2844.png` | Éléments pour tablette (2/5) | 1600×2844 (9:16) |
| 10 | `10_capture_tablette_3_session_agent_1600x2844.png` | Éléments pour tablette (3/5) | 1600×2844 (9:16) |
| 11 | `11_capture_tablette_4_outils_disponibles_1600x2844.png` | Éléments pour tablette (4/5) | 1600×2844 (9:16) |
| 12 | `12_capture_tablette_5_plan_execution_1600x2844.png` | Éléments pour tablette (5/5) | 1600×2844 (9:16) |

À laisser vides : Vidéo (pas de YouTube), Éléments pour Chromebook, Éléments pour Android XR,
Actualités du produit — tous optionnels.

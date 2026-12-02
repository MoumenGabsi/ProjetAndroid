"""Génère rapport.html (diagrammes SVG inclus). Conversion PDF : voir README du dossier."""
import html
import os

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "rapport.html")
T = "#00796B"  # couleur principale
E = html.escape


# ----------------------------------------------------------------------------- SVG helpers
def svg(w, h, body):
    return (f'<svg viewBox="0 0 {w} {h}" width="100%" xmlns="http://www.w3.org/2000/svg" '
            f'font-family="Segoe UI, Arial, sans-serif" font-size="13">'
            '<defs>'
            '<marker id="tri" viewBox="0 0 12 12" refX="11" refY="6" markerWidth="12" markerHeight="12" orient="auto">'
            '<path d="M0,0 L12,6 L0,12 z" fill="white" stroke="#333"/></marker>'
            '<marker id="arr" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="9" markerHeight="9" orient="auto">'
            '<path d="M0,0 L10,5 L0,10" fill="none" stroke="#555"/></marker>'
            f'</defs>{body}</svg>')


def text(x, y, s, anchor="middle", size=13, weight="normal", fill="#222", italic=False):
    st = ' font-style="italic"' if italic else ""
    return (f'<text x="{x}" y="{y}" text-anchor="{anchor}" font-size="{size}" '
            f'font-weight="{weight}" fill="{fill}"{st}>{E(s)}</text>')


def line(x1, y1, x2, y2, dash=False, marker=None, color="#555"):
    d = ' stroke-dasharray="6,4"' if dash else ""
    m = f' marker-end="url(#{marker})"' if marker else ""
    return f'<line x1="{x1}" y1="{y1}" x2="{x2}" y2="{y2}" stroke="{color}" stroke-width="1.3"{d}{m}/>'


def actor(x, y, label):
    return (f'<circle cx="{x}" cy="{y-30}" r="10" fill="white" stroke="#333" stroke-width="1.5"/>'
            + line(x, y - 20, x, y + 5, color="#333") + line(x - 16, y - 10, x + 16, y - 10, color="#333")
            + line(x, y + 5, x - 12, y + 25, color="#333") + line(x, y + 5, x + 12, y + 25, color="#333")
            + text(x, y + 43, label, weight="bold"))


def uc(cx, cy, label, w=200, h=40):
    return (f'<ellipse cx="{cx}" cy="{cy}" rx="{w/2}" ry="{h/2}" fill="#E0F2F1" stroke="{T}" stroke-width="1.3"/>'
            + text(cx, cy + 4, label, size=12))


def cls(x, y, w, name, attrs=(), methods=(), stereo=None, fill="#FFFFFF"):
    lh = 16
    head = 26 + (14 if stereo else 0)
    h = head + 8 + lh * max(1, len(attrs)) + (8 + lh * len(methods) if methods else 0) + 4
    out = f'<rect x="{x}" y="{y}" width="{w}" height="{h}" fill="{fill}" stroke="#333" stroke-width="1.3"/>'
    out += f'<rect x="{x}" y="{y}" width="{w}" height="{head}" fill="{T}" stroke="#333" stroke-width="1.3"/>'
    if stereo:
        out += text(x + w / 2, y + 14, f"«{stereo}»", size=11, fill="white", italic=True)
    out += text(x + w / 2, y + head - 8, name, weight="bold", fill="white")
    cy = y + head + 4
    for a in attrs:
        cy += lh
        out += text(x + 8, cy - 3, a, anchor="start", size=12)
    if not attrs:
        cy += lh
    if methods:
        cy += 4
        out += line(x, cy, x + w, cy, color="#333")
        cy += 4
        for m in methods:
            cy += lh
            out += text(x + 8, cy - 3, m, anchor="start", size=12)
    return out, h


# ----------------------------------------------------------------------------- Use case diagram
def use_case_diagram():
    b = f'<rect x="235" y="30" width="530" height="590" rx="10" fill="#FAFAFA" stroke="#333" stroke-width="1.5"/>'
    b += text(500, 52, "Système CoVoit Étudiant", weight="bold", size=14)
    L, R = 390, 625
    left = {"rech": (L, 85, "Rechercher un trajet"), "cons": (L, 135, "Consulter trajet + carte"),
            "res": (L, 185, "Réserver des places"), "ann": (L, 235, "Annuler une réservation"),
            "cont": (L, 285, "Contacter le conducteur"),
            "pub": (L, 465, "Publier un trajet"), "acc": (L, 515, "Accepter / refuser"),
            "sup": (L, 565, "Supprimer son trajet")}
    right = {"getu": (R, 85, "Gérer les utilisateurs"), "getr": (R, 135, "Gérer les trajets"),
             "stat": (R, 185, "Consulter les statistiques"),
             "auth": (R, 320, "S'authentifier"), "insc": (R, 370, "S'inscrire"),
             "aide": (R, 420, "Consulter l'aide (PDF, vidéo)"), "lang": (R, 470, "Changer la langue")}
    allu = {**left, **right}
    pas, etu, con, adm = (105, 150), (105, 345), (105, 540), (895, 300)

    def link(a, k, side="r"):
        cx, cy, _ = allu[k]
        x2 = cx - 100 if side == "r" else cx + 100
        return line(a[0] + 18, a[1] - 10, x2, cy) if side == "r" else line(a[0] - 18, a[1] - 10, x2, cy)

    for k in ("rech", "cons", "res", "ann", "cont"):
        b += link(pas, k)
    for k in ("pub", "acc", "sup"):
        b += link(con, k)
    for k in ("auth", "insc", "aide", "lang"):
        b += link(etu, k)
    for k in ("getu", "getr", "stat", "auth", "aide", "lang"):
        b += link(adm, k, side="l")
    # généralisation Passager / Conducteur -> Étudiant
    b += line(pas[0], pas[1] + 70, etu[0], etu[1] - 45, marker="tri", color="#333")
    b += line(con[0], con[1] - 45, etu[0], etu[1] + 70, marker="tri", color="#333")
    # include : réserver -> s'authentifier
    b += line(L + 100, 185, R - 95, 312, dash=True, marker="arr")
    b += text(510, 238, "«include»", size=11, italic=True, fill="#555")
    for cx, cy, lab in allu.values():
        b += uc(cx, cy, lab)
    b += actor(*pas, "Étudiant") + actor(*etu, "Utilisateur") + actor(*con, "Conducteur") + actor(*adm, "Administrateur")
    return svg(1000, 640, b)


# ----------------------------------------------------------------------------- Class diagram
def class_diagram():
    b = ""
    # Vue
    b += f'<rect x="20" y="10" width="960" height="92" fill="#FFF8E1" stroke="#333" stroke-width="1.3"/>'
    b += text(500, 30, "«View»  package view  (Activités + adaptateurs)", weight="bold")
    b += text(500, 54, "MainActivity · RegisterActivity · RideListActivity · RideDetailActivity · PublishRideActivity", size=12)
    b += text(500, 72, "MyBookingsActivity · AdminActivity · HelpActivity · StatsActivity (vue Java) · ProfileActivity (vue Java)", size=12)
    b += text(500, 90, "BaseActivity · RideAdapter · BookingAdapter · listener.LoginClickListener · listener.RideItemClickListener", size=12)
    # Contrôleurs
    ctrls = [("AuthController", ["+login(email, mdp)", "+register(...)", "+currentUser()", "+logout()"]),
             ("RideController", ["+publish(...): int", "+search(q): List<Ride>", "+myRides(id)", "+delete(id)"]),
             ("BookingController", ["+book(ride, id, n): int", "+accept(b) / refuse(b)", "+cancel(b)", "+forPassenger(id)"]),
             ("AdminController", ["+studentsCursor(): Cursor", "+toggleBlock(id)", "+deleteUser(id)", "+stats(): int[]"])]
    xs = [20, 265, 510, 755]
    for (n, m), x in zip(ctrls, xs):
        s, h = cls(x, 150, 225, n, [], m, stereo="Controller")
        b += s
        b += line(x + 112, 150 + h, x + 112, 335, dash=True, marker="arr")
    b += line(500, 102, 500, 148, dash=True, marker="arr")
    b += text(560, 130, "utilise", size=11, italic=True, fill="#555")
    # DAO
    daos = [("UserDao", ["+insert(u)", "+findByEmail(e)", "+setBlocked(id, b)", "+delete(id)"]),
            ("RideDao", ["+insert(r)", "+search(q)", "+findByRemoteKey(k)", "+updateSeatsLeft()"]),
            ("BookingDao", ["+insert(b)", "+updateStatus(id, s)", "+findByRide(id)", "+findByPassenger(id)"]),
            ("FirebaseSync", ["+pushRide(r)", "+pushBooking(b)", "+pull(ctx, onDone)", "+deleteRide(k)"]),
            ("DbHelper", ["+onCreate(db)", "+onUpgrade(db, o, n)", "-seed(db)"])]
    xd = [20, 215, 410, 605, 800]
    for (n, m), x in zip(daos, xd):
        st = "SQLiteOpenHelper" if n == "DbHelper" else ("DAO distant" if n == "FirebaseSync" else "DAO")
        s, h = cls(x, 340, 180, n, [], m, stereo=st, fill="#E0F2F1" if n != "FirebaseSync" else "#FFF3E0")
        b += s
    # Les DAO SQLite utilisent DbHelper
    b += f'<polyline points="110,335 110,325 890,325 890,338" fill="none" stroke="#555" stroke-width="1.3" stroke-dasharray="6,4" marker-end="url(#arr)"/>'
    b += line(305, 325, 305, 335, dash=True) + line(500, 325, 500, 335, dash=True)
    b += text(890, 495, "SQLite", size=11, italic=True, fill="#555")
    b += text(780, 530, "Firebase Realtime DB", size=11, italic=True, fill="#555")
    for x in (20, 215, 410, 605):
        b += line(x + 90, 478, x + 90 if x < 600 else 700, 560, dash=True, marker="arr")
    b += text(150, 535, "manipule", size=11, italic=True, fill="#555")
    # Modèles
    u, hu = cls(20, 565, 280, "User", ["-id: long", "-name: String", "-email: String", "-password: String (SHA-256)",
                                       "-phone: String", "-role: ADMIN | STUDENT | DRIVER", "-blocked: boolean"], ["+isAdmin(): boolean"], stereo="Model")
    r, hr = cls(360, 565, 280, "Ride", ["-id: long", "-driverId: long", "-departure, destination: String",
                                        "-date, time: String", "-seatsTotal, seatsLeft: int", "-price: double",
                                        "-remoteKey: String"], ["+getRoute(): String"], stereo="Model")
    k, hk = cls(700, 565, 280, "Booking", ["-id: long", "-rideId: long", "-passengerId: long", "-seats: int",
                                           "-status: PENDING | ACCEPTED |", "   REFUSED | CANCELLED", "-remoteKey: String"], [], stereo="Model")
    b += u + r + k
    y = 565 + 60
    b += line(300, y, 360, y, color="#333") + text(312, y - 6, "1", size=12) + text(345, y - 6, "0..*", size=12)
    b += text(330, y + 16, "conduit", size=11, italic=True)
    b += line(640, y, 700, y, color="#333") + text(652, y - 6, "1", size=12) + text(685, y - 6, "0..*", size=12)
    b += text(670, y + 16, "concerne", size=11, italic=True)
    yb = 565 + max(hu, hk) + 25
    b += f'<polyline points="160,{565+hu} 160,{yb} 840,{yb} 840,{565+hk}" fill="none" stroke="#333" stroke-width="1.3"/>'
    b += text(175, 565 + hu + 14, "1", size=12) + text(820, 565 + hk + 14, "0..*", size=12)
    b += text(500, yb - 6, "réserve (passager)", size=11, italic=True)
    return svg(1000, yb + 15, b)


# ----------------------------------------------------------------------------- E/A diagram (Merise)
def ea_diagram():
    def entity(x, y, name, attrs, w=230):
        h = 32 + 18 * len(attrs) + 8
        s = f'<rect x="{x}" y="{y}" width="{w}" height="{h}" fill="white" stroke="#333" stroke-width="1.5"/>'
        s += f'<rect x="{x}" y="{y}" width="{w}" height="30" fill="{T}" stroke="#333" stroke-width="1.5"/>'
        s += text(x + w / 2, y + 20, name, weight="bold", fill="white")
        for i, a in enumerate(attrs):
            under = a.startswith("#")
            a = a.lstrip("#")
            t = text(x + 10, y + 50 + 18 * i, a, anchor="start", size=12)
            if under:
                t = t.replace("<text ", '<text text-decoration="underline" ')
            s += t
        return s, h

    def rel(cx, cy, name):
        return (f'<ellipse cx="{cx}" cy="{cy}" rx="62" ry="24" fill="#FFF8E1" stroke="#333" stroke-width="1.5"/>'
                + text(cx, cy + 4, name, weight="bold", size=12))

    b = ""
    s1, h1 = entity(30, 30, "UTILISATEUR", ["#id", "name", "email (unique)", "password", "phone", "role", "blocked"])
    s2, h2 = entity(740, 30, "TRAJET", ["#id", "departure", "destination", "date", "time", "seats_total",
                                        "seats_left", "price", "remote_key"])
    s3, h3 = entity(385, 330, "RESERVATION", ["#id", "seats", "status", "remote_key"])
    b += line(260, 110, 438, 110, color="#333") + line(562, 110, 740, 110, color="#333")
    b += rel(500, 110, "PROPOSER")
    b += text(278, 102, "0,n", size=12, weight="bold") + text(718, 102, "1,1", size=12, weight="bold")
    b += line(145, 30 + h1, 145, 400, color="#333") + line(145, 400, 223, 400, color="#333") + line(347, 400, 385, 400, color="#333")
    b += rel(285, 400, "EFFECTUER")
    b += text(160, 30 + h1 + 18, "0,n", size=12, weight="bold") + text(370, 392, "1,1", size=12, weight="bold")
    b += line(855, 30 + h2, 855, 400, color="#333") + line(855, 400, 777, 400, color="#333") + line(653, 400, 615, 400, color="#333")
    b += rel(715, 400, "CONCERNER")
    b += text(870, 30 + h2 + 18, "0,n", size=12, weight="bold") + text(630, 392, "1,1", size=12, weight="bold")
    b += s1 + s2 + s3
    return svg(1000, 330 + h3 + 20, b)


def arch_diagram():
    b = ""
    layers = [("Vue (View)", "Activités XML / Java, adaptateurs, écouteurs", "#FFF8E1"),
              ("Contrôleur (Controller)", "Règles métier : AuthController, RideController, BookingController, AdminController", "#E0F2F1"),
              ("Accès aux données (DAO)", "UserDao · RideDao · BookingDao (SQLite)  +  FirebaseSync (Firebase)", "#E0F2F1"),
              ("Modèle (Model)", "User · Ride · Booking (POJO)", "#FFFFFF")]
    for i, (t, d, f) in enumerate(layers):
        y = 10 + i * 78
        b += f'<rect x="150" y="{y}" width="700" height="58" rx="8" fill="{f}" stroke="{T}" stroke-width="1.5"/>'
        b += text(500, y + 24, t, weight="bold", size=14) + text(500, y + 44, d, size=12)
        if i < 3:
            b += line(500, y + 58, 500, y + 76, marker="arr")
    b += f'<rect x="870" y="166" width="120" height="58" rx="8" fill="#ECEFF1" stroke="#333"/>'
    b += text(930, 190, "SQLite", weight="bold") + text(930, 208, "+ Firebase", size=12)
    b += line(850, 195, 868, 195, marker="arr")
    return svg(1000, 330, b)


# ----------------------------------------------------------------------------- Document
def spec(title, actor, pre, flow, alt, post):
    li = "".join(f"<li>{E(s)}</li>" for s in flow)
    al = "".join(f"<li>{E(s)}</li>" for s in alt)
    return f"""<table class="spec"><tr><th colspan="2">{E(title)}</th></tr>
<tr><td>Acteur(s)</td><td>{E(actor)}</td></tr>
<tr><td>Pré-condition</td><td>{E(pre)}</td></tr>
<tr><td>Scénario nominal</td><td><ol>{li}</ol></td></tr>
<tr><td>Scénarios alternatifs</td><td><ul>{al}</ul></td></tr>
<tr><td>Post-condition</td><td>{E(post)}</td></tr></table>"""


SPECS = [
    spec("UC1 – S'authentifier", "Étudiant, Administrateur", "L'utilisateur possède un compte.",
         ["L'utilisateur saisit son e-mail et son mot de passe.", "Il appuie sur « Se connecter ».",
          "Le système vérifie les identifiants (mot de passe haché SHA-256).",
          "Le système ouvre l'écran correspondant au rôle (liste des trajets ou administration)."],
         ["Champs vides ou identifiants incorrects : message d'erreur.", "Compte bloqué par l'administrateur : accès refusé."],
         "La session est enregistrée (SharedPreferences)."),
    spec("UC2 – S'inscrire", "Étudiant, Conducteur (visiteur)", "Aucune.",
         ["Le visiteur ouvre « S'inscrire ».", "Il saisit nom, e-mail, téléphone et mot de passe.",
          "Il choisit son rôle : Étudiant (passager) ou Conducteur (boutons radio).",
          "Le système valide les champs et crée le compte (rôle STUDENT ou DRIVER, jamais ADMIN).",
          "L'utilisateur est connecté et arrive sur son écran d'accueil selon son rôle."],
         ["E-mail invalide ou déjà utilisé, mot de passe < 6 caractères : message d'erreur."],
         "Un nouvel utilisateur existe dans la table users."),
    spec("UC3 – Publier un trajet", "Conducteur", "Le conducteur est authentifié (rôle DRIVER).",
         ["Le conducteur appuie sur « Publier un trajet » depuis son accueil « Mes trajets ».", "Il saisit départ, destination, date, heure (sélecteurs), places et prix.",
          "Le système valide les données et enregistre le trajet en SQLite.", "Le trajet est envoyé vers Firebase."],
         ["Champs manquants, places hors 1–8 ou prix invalide : message d'erreur.",
          "Utilisateur qui n'est pas conducteur : publication refusée par le contrôleur."],
         "Le trajet est visible par tous les étudiants."),
    spec("UC4 – Réserver des places", "Étudiant (passager)", "L'étudiant est authentifié (rôle STUDENT) ; le trajet a des places libres.",
         ["Le passager recherche un trajet par ville et ouvre son détail (carte et itinéraire).",
          "Il choisit le nombre de places et appuie sur « Réserver ».",
          "Le système crée une réservation EN ATTENTE et décrémente les places libres.",
          "Le conducteur reçoit une notification ; le service de rappel est démarré."],
         ["Places insuffisantes ou réservation déjà existante : refus.", "Un conducteur ne voit pas le bouton « Réserver » ; le contrôleur refuse aussi."],
         "Une réservation PENDING existe ; places libres mises à jour."),
    spec("UC5 – Accepter / refuser une réservation", "Conducteur", "Une réservation existe sur un de ses trajets.",
         ["Le conducteur ouvre son trajet depuis son accueil « Mes trajets ».", "Il touche une réservation et choisit Accepter ou Refuser.",
          "Le système met à jour le statut (et libère les places en cas de refus).",
          "Le passager reçoit une notification."],
         ["Le conducteur peut aussi appeler ou envoyer un SMS au passager (Intents implicites)."],
         "Statut ACCEPTED ou REFUSED."),
    spec("UC6 – Gérer les utilisateurs", "Administrateur", "L'administrateur est authentifié.",
         ["L'administrateur consulte la liste des étudiants et conducteurs, avec leur rôle (SimpleCursorAdapter + ViewBinder).",
          "Il sélectionne un utilisateur : bloquer/débloquer, supprimer, appeler ou envoyer un SMS.",
          "Le système applique l'action dans la base."],
         ["Suppression : confirmation demandée ; les trajets et réservations de l'étudiant sont supprimés (ON DELETE CASCADE)."],
         "L'utilisateur bloqué ne peut plus se connecter et ses trajets sont masqués."),
]

REQS = [
    ("Au moins deux utilisateurs", "Trois rôles : Administrateur (ADMIN), Étudiant-passager (STUDENT) qui réserve, Conducteur (DRIVER) qui publie"),
    ("Activités avec vues XML", "MainActivity, RegisterActivity, RideListActivity, RideDetailActivity, PublishRideActivity, MyBookingsActivity, AdminActivity, HelpActivity"),
    ("Activités avec vues Java", "StatsActivity et ProfileActivity (interfaces construites entièrement en code)"),
    ("Écouteurs explicites", "Classes nommées LoginClickListener et RideItemClickListener ; PublishRideActivity implements OnClickListener"),
    ("Écouteurs implicites", "Classes anonymes (new View.OnClickListener(){…}), TextWatcher, expressions lambda"),
    ("Intents explicites", "Navigation entre activités avec putExtra(ride_id)"),
    ("Intents implicites", "Appel (ACTION_CALL / ACTION_DIAL), SMS (ACTION_SENDTO smsto:), partage (ACTION_SEND + chooser), carte (geo:), PDF (ACTION_VIEW), PendingIntent des notifications"),
    ("Ressources avec qualificateurs", "Langue : values (fr), values-en, values-ar · Résolution : drawable-mdpi/hdpi/xhdpi/xxhdpi (banner.png), mipmap-*dpi · Écran : values-sw600dp · Orientation : layout-land · Thème : values-night"),
    ("Chaînes, images, vidéo, audio", "strings.xml + plurals (3 langues), icônes vectorielles et image bitmap, vidéo res/raw/tutorial.mp4, son res/raw/notification_sound.wav"),
    ("Fichier PDF externe", "Manuel d'utilisation assets/manuel_utilisateur.pdf, ouvert par un lecteur PDF via FileProvider"),
    ("Notifications", "Canal « Covoiturage » : nouvelle réservation, réservation acceptée / refusée, rappel de trajet"),
    ("Service (optionnel)", "RideReminderService : rappel du trajet après la réservation"),
    ("Base de données", "SQLite locale (SQLiteOpenHelper) + Firebase Realtime Database (synchronisation entre téléphones)"),
    ("MVC + DAO", "Packages model / view / controller / dao ; UserDao, RideDao, BookingDao, FirebaseSync"),
    ("Cartographie", "OpenStreetMap (osmdroid) : marqueurs départ / destination et itinéraire routier (OSRM)"),
]


def shot(f, cap):
    return f'<figure class="shot"><img src="img/{f}"><figcaption>{E(cap)}</figcaption></figure>'


def build():
    req_rows = "".join(f"<tr><td>{E(a)}</td><td>{E(b)}</td></tr>" for a, b in REQS)
    doc = f"""<!doctype html><html lang="fr"><head><meta charset="utf-8"><title>Rapport – CoVoit Étudiant</title>
<style>
@page {{ size: A4; margin: 18mm 16mm; }}
body {{ font-family: "Segoe UI", Arial, sans-serif; color:#222; font-size: 11pt; line-height:1.45; }}
h1 {{ color:{T}; font-size: 20pt; margin: 0 0 6px; }}
h2 {{ color:{T}; border-bottom: 2px solid {T}; padding-bottom:3px; margin-top: 26px; font-size: 15pt; }}
h3 {{ color:#004D40; font-size: 12pt; margin-bottom:4px; }}
.cover {{ height: 245mm; display:flex; flex-direction:column; justify-content:center; text-align:center; page-break-after: always; }}
.cover img {{ width: 70%; margin: 20px auto; }}
.cover .t {{ font-size: 30pt; color:{T}; font-weight:700; }}
.cover .s {{ font-size: 15pt; color:#455A64; }}
.cover .meta {{ margin-top: 40px; font-size: 12pt; line-height:1.9; }}
table {{ border-collapse: collapse; width:100%; margin: 8px 0 14px; page-break-inside: avoid; }}
th, td {{ border:1px solid #B0BEC5; padding:5px 8px; vertical-align: top; text-align:left; font-size:10pt; }}
th {{ background:{T}; color:white; }}
.spec td:first-child {{ width: 24%; font-weight:600; background:#F1F8F7; }}
.spec ol, .spec ul {{ margin:0; padding-left:18px; }}
.diagram {{ border:1px solid #CFD8DC; padding:8px; margin: 10px 0; page-break-inside: avoid; }}
.break {{ page-break-before: always; }}
.shots {{ display:flex; flex-wrap:wrap; gap:10px; justify-content:space-between; }}
.shot {{ width: 31%; margin:0; text-align:center; page-break-inside: avoid; }}
.shot img {{ width:100%; border:1px solid #CFD8DC; }}
figcaption {{ font-size:9pt; color:#546E7A; }}
code {{ background:#ECEFF1; padding:0 3px; border-radius:3px; font-size:9.5pt; }}
</style></head><body>

<div class="cover">
  <div class="t">CoVoit Étudiant</div>
  <div class="s">Application Android de covoiturage entre étudiants</div>
  <img src="../../app/src/main/res/drawable-xxhdpi/banner.png">
  <div class="s">Mini-projet — Programmation Mobile (Développement natif Android)</div>
  <div class="meta">Réalisé par : <b>Moumen Gabsi</b><br>Enseignant : Dr. Malek Ben Salem<br>Année universitaire 2026 – 2027</div>
</div>

<h1>Sommaire</h1>
<ol>
<li>Description du sujet</li><li>Acteurs (utilisateurs)</li><li>Spécification des cas d'utilisation</li>
<li>Architecture MVC et DAO</li><li>Diagramme de classes</li><li>Conception de la base de données (modèle Entité/Association)</li>
<li>Couverture du cahier des charges</li><li>Captures d'écran</li><li>Conclusion</li>
</ol>

<h2>1. Description du sujet</h2>
<p><b>CoVoit Étudiant</b> est une application Android native (Java) de covoiturage destinée aux étudiants.
Un <b>conducteur</b> qui se rend à l'université ou dans une autre ville <b>publie un trajet</b> (départ, destination,
date, heure, nombre de places, prix par place). Les <b>étudiants</b> (passagers) <b>recherchent</b> un trajet par ville, consultent
son <b>itinéraire sur une carte OpenStreetMap</b>, <b>réservent</b> des places et <b>contactent le conducteur</b> par appel
ou par SMS. Le conducteur accepte ou refuse les demandes ; chaque étape déclenche une <b>notification</b>.</p>
<p>Un <b>administrateur</b> supervise la plateforme : il consulte et bloque/supprime les comptes, supprime les
trajets abusifs et consulte des statistiques. Les données sont stockées dans une base <b>SQLite</b> locale et les trajets
et réservations sont <b>synchronisés entre les téléphones</b> via <b>Firebase Realtime Database</b>.
L'application est disponible en <b>français, anglais et arabe</b> et inclut une aide (vidéo tutoriel, manuel PDF).</p>

<h2>2. Acteurs</h2>
<table><tr><th>Acteur</th><th>Description</th><th>Fonctionnalités principales</th></tr>
<tr><td><b>Administrateur</b><br><code>role = ADMIN</code></td><td>Responsable de la plateforme (compte unique créé à l'installation).</td>
<td>Gérer les étudiants et conducteurs (bloquer, débloquer, supprimer, contacter), gérer les trajets, consulter les statistiques.</td></tr>
<tr><td><b>Étudiant</b> (passager)<br><code>role = STUDENT</code></td><td>Utilisateur inscrit qui cherche une place. Il ne peut pas publier de trajet.</td>
<td>Rechercher un trajet, voir la carte, réserver, annuler, appeler / envoyer un SMS au conducteur.</td></tr>
<tr><td><b>Conducteur</b><br><code>role = DRIVER</code></td><td>Utilisateur inscrit qui propose des places. Il ne peut pas réserver.</td>
<td>Publier un trajet, accepter / refuser les réservations, appeler le passager, supprimer son trajet.</td></tr></table>
<p>Le rôle (étudiant ou conducteur) est choisi à l'inscription. Les deux spécialisent un <b>utilisateur</b> générique qui
peut s'inscrire, s'authentifier, consulter l'aide, changer la langue et recevoir des notifications. Les règles sont
vérifiées à deux niveaux : l'interface masque les actions interdites et les contrôleurs les refusent
(<code>RideController.publish</code>, <code>BookingController.book</code>).</p>

<h2 class="break">3. Spécification des cas d'utilisation</h2>
<h3>3.1 Diagramme de cas d'utilisation</h3>
<div class="diagram">{use_case_diagram()}</div>
<h3>3.2 Descriptions textuelles</h3>
{''.join(SPECS)}

<h2 class="break">4. Architecture MVC et DAO</h2>
<p>L'application suit le patron <b>Modèle – Vue – Contrôleur</b>. Les activités (vues) ne manipulent jamais directement
la base : elles appellent des <b>contrôleurs</b> qui appliquent les règles métier et délèguent l'accès aux données à des
<b>DAO</b>. <code>DbHelper</code> hérite de <code>SQLiteOpenHelper</code> (création et mise à jour du schéma) ;
<code>UserDao</code>, <code>RideDao</code> et <code>BookingDao</code> encapsulent les requêtes SQL ;
<code>FirebaseSync</code> est un DAO distant qui synchronise les trajets et réservations avec Firebase.</p>
<div class="diagram">{arch_diagram()}</div>

<h2 class="break">5. Diagramme de classes</h2>
<div class="diagram">{class_diagram()}</div>

<h2 class="break">6. Conception de la base de données</h2>
<h3>6.1 Modèle Entité / Association</h3>
<div class="diagram">{ea_diagram()}</div>
<h3>6.2 Modèle relationnel (SQLite)</h3>
<ul>
<li><b>users</b> (<u>id</u>, name, email UNIQUE, password, phone, role ∈ {{ADMIN, STUDENT, DRIVER}}, blocked)</li>
<li><b>rides</b> (<u>id</u>, #driver_id → users.id, departure, destination, date, time, seats_total, seats_left, price, remote_key UNIQUE)</li>
<li><b>bookings</b> (<u>id</u>, #ride_id → rides.id, #passenger_id → users.id, seats, status, remote_key UNIQUE)</li>
</ul>
<p>Les clés étrangères sont déclarées avec <code>ON DELETE CASCADE</code> : supprimer un utilisateur supprime ses trajets et
réservations. Les mots de passe sont stockés hachés (SHA-256). La colonne <code>remote_key</code> relie chaque ligne à son
nœud Firebase (<code>/rides/{{key}}</code>, <code>/bookings/{{key}}</code>).</p>

<h2 class="break">7. Couverture du cahier des charges</h2>
<table><tr><th style="width:30%">Exigence</th><th>Réalisation</th></tr>{req_rows}</table>

<h2 class="break">8. Captures d'écran</h2>
<div class="shots">
{shot("login.png", "Inscription : choix du rôle Étudiant / Conducteur")}
{shot("trajets.png", "Accueil étudiant : recherche, pas de bouton Publier")}
{shot("detail.png", "Détail : carte OSM, itinéraire, appel / SMS")}
{shot("admin.png", "Administration : utilisateurs et leur rôle")}
{shot("stats.png", "Statistiques (vue construite en Java)")}
{shot("aide.png", "Aide : image par densité, vidéo, audio, PDF, langues")}
</div>

<h2>9. Conclusion</h2>
<p>Ce mini-projet a permis de mettre en œuvre l'ensemble des notions du cours : activités et cycle de vie, vues XML et
Java, écouteurs explicites et implicites, Intents explicites et implicites, ressources alternatives, notifications,
services et persistance des données avec SQLite, le tout organisé selon le patron MVC avec une couche DAO.
L'application a été enrichie par une carte OpenStreetMap avec itinéraire et par une synchronisation Firebase qui permet
à plusieurs téléphones de partager trajets et réservations. Les perspectives sont la synchronisation des comptes via
Firebase Authentication, le paiement en ligne et la notation des conducteurs.</p>
</body></html>"""
    open(OUT, "w", encoding="utf-8").write(doc)
    print("written", OUT)


if __name__ == "__main__":
    build()

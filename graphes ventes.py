from pathlib import Path
import pandas as pd
import matplotlib.pyplot as plt

"""
Génère les différents graphes de ventes sur base du csv combiné
"""

# =========================
# 1. Paramètres et chemins
# =========================
annee = "2025"  # Année de ventes
HEURE_DEBUT_JOURNEE = 8  # Début de journée à 8h
INPUT_FILE = f"./ventes/{annee}/ventes_{annee}.csv"
OUTPUT_DIR = Path(f"./graphes/{annee}")
OUTPUT_DIR.mkdir(parents=True, exist_ok=True)

# =========================
# 2. Chargement du CSV
# =========================
df = pd.read_csv(INPUT_FILE, sep=";", encoding="utf-8")

# Conversion des montants et dates
df["Total"] = df["Total"].str.replace(",", ".", regex=False).astype(float)
df["Prix"] = pd.to_numeric(df["Prix"].astype(str).str.replace(",", ".", regex=False))
df["Date"] = pd.to_datetime(df["Date"], dayfirst=True)

# =========================
# 3. Fonction utilitaire pour barplot
# =========================
def format_number(v, is_currency=False):
    """
    Formate un nombre pour l'affichage au-dessus des barres :
    - Pas de décimales si elles sont nulles
    - Ajout optionnel du symbole €
    - Pour les grands nombres, on peut ajouter un séparateur ou k
    """
    if v == int(v):  # nombre entier
        s = f"{int(v)}"
    else:
        s = f"{v:.2f}".rstrip("0").rstrip(".")  # supprime les 0 inutiles
    if is_currency:
        s += " €"
    return s

def plot_bar(series, title, ylabel, output_file=None, is_int=False, is_currency=False):
    plt.figure(figsize=(15, 6))
    series.plot(kind="bar", color="skyblue")
    plt.title(title)
    plt.xlabel(series.index.name)
    plt.ylabel(ylabel)
    plt.xticks(rotation=60, ha="right", fontsize=10)
    # Affichage des valeurs au-dessus des barres
    for i, v in enumerate(series):
        if is_int:
            text = f"{int(v)}"
        else:
            text = format_number(v, is_currency=is_currency)
        plt.text(i, v + 0.03 * v, text, ha='center', va='bottom', fontsize=9)
    plt.tight_layout()
    if output_file:
        plt.savefig(output_file)
        print(f"Graphe généré : {output_file}")
    plt.close()

# =========================
# 4. Quantité vendue par produit
# =========================
qty_by_product = df.groupby("Boisson")["Quantité"].sum().sort_values(ascending=False)
plot_bar(qty_by_product, "Quantité vendue par produit", "Quantité",
         OUTPUT_DIR / "quantite_par_produit.png", is_int=True)

# =========================
# 4b. Diagramme de Pareto des quantités vendues
# =========================
# 1. Trier par quantité décroissante
df_qty_pareto = qty_by_product.sort_values(ascending=False)

# 2. Calcul de la part (%) et cumulée
qty_total = df_qty_pareto.sum()
df_qty_percent = df_qty_pareto / qty_total * 100
df_qty_cum = df_qty_percent.cumsum()

# 3. Création du diagramme de Pareto
fig, ax1 = plt.subplots(figsize=(15, 6))

# Barplot des quantités
ax1.bar(df_qty_pareto.index, df_qty_pareto, color='skyblue')
ax1.set_xlabel("Produit")
ax1.set_ylabel("Quantité vendue")
ax1.set_title("Diagramme de Pareto des quantités vendues par produit")
ax1.tick_params(axis='x', rotation=60)

# Ajout des valeurs au-dessus des barres
for i, v in enumerate(df_qty_pareto):
    ax1.text(i, v + 0.03 * v, f"{int(v)}", ha='center', va='bottom', fontsize=9)

# Courbe cumulative sur un second axe
ax2 = ax1.twinx()
ax2.plot(df_qty_pareto.index, df_qty_cum, color='red', marker='o', linestyle='-', linewidth=2)
ax2.set_ylabel("Quantité cumulée (%)")
ax2.yaxis.set_major_formatter(lambda x, pos: f"{int(x)}%")

# Ligne des 80% pour visualiser la règle des 80/20
ax2.axhline(80, color='green', linestyle='--', linewidth=1)
ax2.text(len(df_qty_pareto)-1, 82, "80% Quantités", color='green', fontsize=10, ha='right')

plt.tight_layout()
output_file = OUTPUT_DIR / "pareto_quantites.png"
plt.savefig(output_file)
plt.close()
print(f"Graphe Pareto des quantités généré : {output_file}")

# =========================
# 5. Chiffre d'affaires par produit
# =========================
revenue_by_product = df.groupby("Boisson")["Total"].sum().sort_values(ascending=False)
plot_bar(revenue_by_product, "Chiffre d'affaires par produit (€)", "€",
         OUTPUT_DIR / "ca_par_produit.png")

# =========================
# 5b. Diagramme de Pareto du chiffre d'affaires
# =========================
# 1. Trier par chiffre d'affaires décroissant (déjà fait)
df_pareto = revenue_by_product.sort_values(ascending=False)

# 2. Calcul de la part (%) et cumulée
ca_total = df_pareto.sum()
df_pareto_percent = df_pareto / ca_total * 100
df_pareto_cum = df_pareto_percent.cumsum()

# 3. Création du diagramme de Pareto
fig, ax1 = plt.subplots(figsize=(15, 6))

# Barplot du CA
ax1.bar(df_pareto.index, df_pareto, color='skyblue')
ax1.set_xlabel("Produit")
ax1.set_ylabel("Chiffre d'affaires (€)")
ax1.set_title("Diagramme de Pareto du chiffre d'affaires par produit")
ax1.tick_params(axis='x', rotation=60)

# Ajout des valeurs au-dessus des barres
for i, v in enumerate(df_pareto):
    ax1.text(i, v + 0.03 * v, format_number(v), ha='center', va='bottom', fontsize=9)

# Courbe cumulative sur un second axe
ax2 = ax1.twinx()
ax2.plot(df_pareto.index, df_pareto_cum, color='red', marker='o', linestyle='-', linewidth=2)
ax2.set_ylabel("CA cumulé (%)")
ax2.yaxis.set_major_formatter(lambda x, pos: f"{int(x)}%")

# Ligne des 80% pour la règle des 80/20
ax2.axhline(80, color='green', linestyle='--', linewidth=1)
ax2.text(len(df_pareto)-1, 82, "80% CA", color='green', fontsize=10, ha='right')

plt.tight_layout()
output_file = OUTPUT_DIR / "pareto_ca.png"
plt.savefig(output_file)
plt.close()
print(f"Graphe Pareto généré : {output_file}")

# =========================
# 6. Évolution du chiffre d'affaires cumulé par jour
# =========================
# Décalage de l'heure pour début de journée
df["Date_shifted"] = df["Date"] - pd.Timedelta(hours=HEURE_DEBUT_JOURNEE)
df["Jour"] = df["Date_shifted"].dt.date

for jour, df_jour in df.groupby("Jour"):
    df_jour = df_jour.sort_values("Date").copy()
    df_jour["CA_cumule"] = df_jour["Total"].cumsum()

    plt.figure(figsize=(10, 6))
    plt.plot(df_jour["Date"], df_jour["CA_cumule"], marker="o", color="green")
    plt.title(f"Évolution du chiffre d'affaires – {jour} (8h → 8h)")
    plt.xlabel("Heure")
    plt.ylabel("€ cumulés")
    plt.xticks(rotation=45)
    plt.grid(True)
    plt.tight_layout()

    # Sauvegarde
    output_file = OUTPUT_DIR / f"ca_{jour}.png"
    plt.savefig(output_file)
    plt.close()
    print(f"Graphe généré : {output_file}")
from pathlib import Path
import pandas as pd
import matplotlib.pyplot as plt

"""
Génère :
1. Graphes globaux (quantités, CA, Pareto) depuis resume_{annee}.csv
2. Évolution journalière du CA depuis ventes_{annee}.csv
"""

# =========================
# 1. Paramètres et chemins
# =========================
annee = "2025"
HEURE_DEBUT_JOURNEE = 8

RESUME_FILE = f"./ventes/{annee}/resume_{annee}.csv"
VENTES_FILE = f"./ventes/{annee}/ventes_{annee}.csv"

OUTPUT_DIR = Path(f"./graphes/{annee}")
OUTPUT_DIR.mkdir(parents=True, exist_ok=True)

# =========================
# 2. Fonctions utilitaires
# =========================
def format_number(v, is_currency=False):
    if v == int(v):
        s = f"{int(v)}"
    else:
        s = f"{v:.2f}".rstrip("0").rstrip(".")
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
    for i, v in enumerate(series):
        text = f"{int(v)}" if is_int else format_number(v, is_currency=is_currency)
        plt.text(i, v + 0.03 * v, text, ha='center', va='bottom', fontsize=9)
    plt.tight_layout()
    if output_file:
        plt.savefig(output_file)
        print(f"Graphe généré : {output_file}")
    plt.close()

def plot_pareto(series, title, ylabel, output_file=None, is_int=False, is_currency=False):
    df_sorted = series.sort_values(ascending=False)
    total = df_sorted.sum()
    cum_percent = (df_sorted / total * 100).cumsum()

    fig, ax1 = plt.subplots(figsize=(15, 6))
    ax1.bar(df_sorted.index, df_sorted, color='skyblue')
    ax1.set_xlabel("Produit")
    ax1.set_ylabel(ylabel)
    ax1.set_title(title)
    ax1.tick_params(axis='x', rotation=60)
    for i, v in enumerate(df_sorted):
        text = f"{int(v)}" if is_int else format_number(v, is_currency=is_currency)
        ax1.text(i, v + 0.03 * v, text, ha='center', va='bottom', fontsize=9)

    ax2 = ax1.twinx()
    ax2.plot(df_sorted.index, cum_percent, color='red', marker='o', linestyle='-', linewidth=2)
    ax2.set_ylabel(f"{ylabel} cumulée (%)")
    ax2.yaxis.set_major_formatter(lambda x, pos: f"{int(x)}%")
    ax2.axhline(80, color='green', linestyle='--', linewidth=1)
    ax2.text(len(df_sorted)-1, 82, "80%", color='green', fontsize=10, ha='right')

    plt.tight_layout()
    if output_file:
        plt.savefig(output_file)
        plt.close()
        print(f"Graphe Pareto généré : {output_file}")

# =========================
# 3. Graphes globaux depuis resume_{annee}.csv
# =========================
df_resume = pd.read_csv(RESUME_FILE, sep=";", encoding="utf-8")
df_resume.columns = df_resume.columns.str.strip()

# Conversion numérique
df_resume["Quantité Totale"] = df_resume["Quantité Totale"].str.replace(",", ".", regex=False).astype(float)
df_resume["Prix Total"] = df_resume["Prix Total"].str.replace(",", ".", regex=False).astype(float)

# Exclure tickets rendus et total global
df_resume = df_resume[~df_resume["Boisson"].str.contains("Ticket|TOTAL GLOBAL|Caution rendue", case=False)]

# Quantité vendue
qty_by_product = df_resume.set_index("Boisson")["Quantité Totale"].sort_values(ascending=False)
plot_bar(qty_by_product, "Quantité vendue par produit", "Quantité",
         OUTPUT_DIR / "quantite_par_produit.png", is_int=True)
plot_pareto(qty_by_product, "Diagramme de Pareto des quantités vendues par produit", "Quantité",
            OUTPUT_DIR / "pareto_quantites.png", is_int=True)

# Chiffre d'affaires
revenue_by_product = df_resume.set_index("Boisson")["Prix Total"].sort_values(ascending=False)
plot_bar(revenue_by_product, "Chiffre d'affaires par produit (€)", "€",
         OUTPUT_DIR / "ca_par_produit.png")
plot_pareto(revenue_by_product, "Diagramme de Pareto du chiffre d'affaires par produit", "€",
            OUTPUT_DIR / "pareto_ca.png", is_currency=False)

# =========================
# 4. Évolution journalière du CA depuis ventes_{annee}.csv
# =========================
df_ventes = pd.read_csv(VENTES_FILE, sep=";", encoding="utf-8")
df_ventes.columns = df_ventes.columns.str.strip()
df_ventes["Total"] = df_ventes["Total"].str.replace(",", ".", regex=False).astype(float)
df_ventes["Date"] = pd.to_datetime(df_ventes["Date"], dayfirst=True)

# Décalage pour début de journée à 8h
df_ventes["Date_shifted"] = df_ventes["Date"] - pd.Timedelta(hours=HEURE_DEBUT_JOURNEE)
df_ventes["Jour"] = df_ventes["Date_shifted"].dt.date

for jour, df_jour in df_ventes.groupby("Jour"):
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

    output_file = OUTPUT_DIR / f"ca_{jour}.png"
    plt.savefig(output_file)
    plt.close()
    print(f"Graphe généré : {output_file}")
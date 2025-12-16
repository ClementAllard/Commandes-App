import pandas as pd
import glob
import os
import zipfile
from io import TextIOWrapper

"""
Combine les csv de ventes et de résumés contenus dans les ZIP.
"""

annee = "2025"
dossier = f"./ventes/{annee}"
os.makedirs(dossier, exist_ok=True)

# Fichiers ZIP
zip_files = glob.glob(os.path.join(dossier, f"export_{annee}_*.zip"))

if not zip_files:
    raise ValueError("Aucun fichier ZIP trouvé.")

dfs_ventes = []
dfs_resume = []

for zip_path in zip_files:
    with zipfile.ZipFile(zip_path, "r") as z:
        for nom_fichier in z.namelist():

            # CSV de ventes
            if nom_fichier.startswith(f"ventes_{annee}") and nom_fichier.endswith(".csv"):
                with z.open(nom_fichier) as f:
                    dfs_ventes.append(
                        pd.read_csv(TextIOWrapper(f, encoding="utf-8"),
                                    sep=";", decimal=",")
                    )

            # CSV de résumé
            if nom_fichier.startswith(f"resume_{annee}") and nom_fichier.endswith(".csv"):
                with z.open(nom_fichier) as f:
                    dfs_resume.append(
                        pd.read_csv(TextIOWrapper(f, encoding="utf-8"),
                                    sep=";", decimal=",")
                    )

# Vérifications
if not dfs_ventes:
    raise ValueError("Aucun CSV de ventes trouvé dans les ZIP.")

if not dfs_resume:
    raise ValueError("Aucun CSV de résumé trouvé dans les ZIP.")

ORDRE_BOISSONS = [
    "Ticket 2€",
    "Eau plate",
    "Eau pétillante",
    "Coca",
    "Coca zéro",
    "Limonade",
    "Café",
    "Chocolat Chaud",
    "Jus de pommes",
    "Jus pommes et poires",
    "Ticket rendu -2€",
    "Ticket 2.50€",
    "Pils",
    "Vin rouge",
    "Vin blanc",
    "Rosé",
    "Ticket rendu -2.50€",
    "Ticket 3€",
    "Diôle rosée",
    "Blanche",
    "Vin chaud",
    "Soupe à l'oignon",
    "Hot-dog",
    "Gaufre",
    "Croque-monsieur",
    "Ticket rendu -3€",
    "Ticket 3.50€",
    "Troll",
    "Martini rouge",
    "Martini blanc",
    "Porto rouge",
    "Porto blanc",
    "Ricard",
    "Carlsberg 0°",
    "La Corne 0.4°",
    "Ticket rendu -3.50€",
    "Ticket 4€",
    "Pêche Mel' Bush",
    "Moinette",
    "Bush de Noël",
    "Quintine de Noël",
    "Bon Secours de Noël",
    "Bon Secours Emérite",
    "Cava (verre)",
    "Ticket rendu -4€",
    "Ticket 4.50€",
    "Paix Dieu (verre)",
    "Ticket rendu -4.50€",
    "Ticket 8€",
    "Tartiflette",
    "Planche apéro",
    "Caution planche",
    "Caution rendue",
    "Ticket rendu -8€",
    "Ticket 9€",
    "Moinette (bouteille)",
    "Ticket rendu -9€",
    "Ticket 11€",
    "Paix Dieu (bouteille)",
    "Ticket rendu -11€",
    "Ticket 17€",
    "Cava (bouteille)",
    "Ticket rendu -17€"
]

# Concaténation
df_ventes_final = pd.concat(dfs_ventes, ignore_index=True)
# Agrégation des résumés : total par produit (tous vendeurs confondus)
df_resume_final = (
    pd.concat(dfs_resume, ignore_index=True)
      .groupby("Boisson", as_index=False)
      .agg({
          "Quantité Totale": "sum",
          "Prix Total": "sum"
      })
)

# Trié par ordre de boissons
df_resume_final["Boisson"] = pd.Categorical(
    df_resume_final["Boisson"],
    categories=ORDRE_BOISSONS,
    ordered=True
)
df_resume_final = df_resume_final.sort_values("Boisson")
df_resume_final = df_resume_final.dropna(subset=["Boisson"])

# Calcul du total global
total_global = pd.DataFrame({
    "Boisson": ["TOTAL GLOBAL"],
    "Quantité Totale": [df_resume_final["Quantité Totale"].sum()],
    "Prix Total": [df_resume_final["Prix Total"].sum()]
})

# Ajout du total gloabal à la fin
df_resume_final = pd.concat([df_resume_final, total_global], ignore_index=True)

# Sauvegarde
df_ventes_final.to_csv(
    os.path.join(dossier, f"ventes_{annee}.csv"),
    sep=";",
    decimal=",",
    index=False
)

df_resume_final.to_csv(
    os.path.join(dossier, f"resume_{annee}.csv"),
    sep=";",
    decimal=",",
    index=False
)

print("CSV de ventes et résumés combinés avec succès !")
import pandas as pd
import glob
import os

"""
Combine les csv de ventes de tous les serveurs en un seul csv qui sera utilisé pour générer les graphes.
"""

# Chemin vers le dossier contenant les CSV
annee = "2025"  #Année de ventes
dossier = "./ventes/" + annee
pattern = os.path.join(dossier, f"ventes_{annee}_*.csv")

# Création du dossier si absent
os.makedirs(dossier, exist_ok=True)

# Liste de tous les fichiers CSV
fichiers_csv = glob.glob(pattern)

if not fichiers_csv:
    raise ValueError("Aucun fichier CSV trouvé à combiner.")

# Lecture et concaténation
dfs = [
    pd.read_csv(f, sep=";", decimal=",")
    for f in fichiers_csv
]

df_final = pd.concat(dfs, ignore_index=True)

# Sauvegarde du CSV combiné
df_final.to_csv(
    os.path.join(dossier, f"ventes_{annee}.csv"),
    sep=";",
    decimal=",",
    index=False
)

print("CSV combiné créé avec succès !")
import pandas as pd
import glob
import os

# Chemin vers le dossier contenant les CSV
annee = "2025"  #Année de ventes
dossier = "./ventes/" + f"{annee}"
pattern = os.path.join(dossier, "ventes_*.csv")

# Liste de tous les fichiers CSV
fichiers_csv = glob.glob(pattern)

# Lecture et concaténation
dfs = [
    pd.read_csv(f, sep=";", decimal=",")
    for f in fichiers_csv
]

df_final = pd.concat(dfs, ignore_index=True)

# Sauvegarde du CSV combiné
df_final.to_csv("./ventes/" + f"{annee}" + "/ventes_" + f"{annee}" + ".csv", sep=";", decimal=",", index=False)

print("CSV combiné créé avec succès !")
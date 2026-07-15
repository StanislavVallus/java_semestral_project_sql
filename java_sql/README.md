# Třetí domácí úloha: export do CSV souboru

Vaším třetím úkolem je implementovat export z databáze do CSV souboru.
V rozhraní `CsvExportable` deklaruje chování exportovacího dotazu (viz JavaDoc rozhraní).
Rozhraní `SelectQueryBuilder` rozšiřuje právě rozhraní `CsvExportable`. Důležité je poznamenat, že dotaz
standardně vrací výsledek a jako vedlejší efekt exportuje výsledek do CSV souboru. Chování exportu do souboru je
definováno takto:

- Pokud je soubor nalezen, přepíše se.
- Pokud není nalezen, vytvoří se nový.

Formát CSV souboru lze vidět na příkladu níže:

```
    id,name,age
    1,John Doe,30
    2,,25
```

Pořadí sloupců v souboru je stejné jako v dotazu. Pokud se jedná o dotaz, který selectuje všechny sloupce, pořadí je
stejné jako
ve schématu tabulky. Pokud je hodnota null bude ve výsledném souboru obsažen prázdný string `""` (bez uvozovek).

Detailnější dokumentaci lze najít v JavaDocu rozhraní `CsvExportable`. Ukázky výsledků exportu najdete v testech.
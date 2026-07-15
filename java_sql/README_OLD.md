# Druhá domácí úloha: Pokročilé dotazování a indexování

Pro zadání domácí úlohy je nejprve zapotřebí přidat remote repozitář do vašeho lokálního a následně
si z tohoto repozitáře zadání pullnout:

```shell
#Config your repo
git config --global user.name "Petr Novak"                                    # Can be skipped if already set for all git projects
git config --global user.email "xnovak@fi.muni.cz"                            # Can be skipped if already set for all git projects
git config pull.rebase false                                                  # Instructs git how to handle pulls
git config alias.next 'pull -X theirs --allow-unrelated-histories --no-edit'  # Creates alias git next, giving you a simpler command for pulling the next assignment
git remote add hw-java https://gitlab.fi.muni.cz/pb162/homework-01/sqlike.git # Adds remote repository to local

#Switch to main branch (after you have finished the first assignment)
git status                                 # Should be clean
git switch main                            # Switch to the main branch
git pull origin main                       # Make sure the local main is synced with origin main

#Get the next assignment
git next hw-java hw-XY-assignment          # get an assignment for hw-XY
git push origin main                       # Push the assignment into origin main
git switch -c development-02               # Create new branch for implementation 

```

Druhá domácí úloha rozšiřuje rozhraní databáze o pokročilé dotazování a indexování. Hlavní změna rozhraní je
na straně package `query`, přičemž je **umožněno** v rozumné míře upravovat i rozhraní v balíku `data`. Rozhraní balíku
`query` prosím neupravujte, pouze implementujte. V úkolu se mění některé rozhraní již implementované v hw01. Vaším
úkolem
je také rozšířit implementaci rozhraní `Queries` a implementovat vše co je po vás požadováno v rozhraní `Dsl`

### Změny v rozhraní

- změněn datový typ `payload` v `QueryResult` na `Optional<Iterable<ResultRow>>`
- změněn datový typ `errorMessage` v `QueryResult` na `Optional<String>`
- vytvořen nový datový typ `ResultRow`, který reprezentuje jeden řádek výsledku dotazu a zaručuje typovou bezpečnost.
  Více informací je přímo v rozhraní
- Napříč několika rozhraními jsou nově využita rozhraní z balíku `field`.
  Týká se to především `SelectQueryBuilder`. Více o tomto balíku níže.

### package `field`

Pro možnosti vykonání některých operací bylo nutné vytvořit rozhraní `field`. To specifikuje možnosti:

- porovnání hodnot (`ComparableField`)
- přejmenovávání pomocí `AS` (`AliasField`)
- Práci s agregáty (`AggregateField`)
- Sloupce (`ColumnField`)
- Řazení (`OrderField`) a vytváření např seřazených indexů (`OrderField`)
- Vytváření tabulek (`TableField`)
- Vytváření podmínek pro `WHERE` a `HAVING` (`Condition`)

Berte na vědomí, že některé z těcho `field`s byly využity i na rozhraní použitá v předcházejícím úkolu,
je tedy potřeba poupravit vámi implementovaný kód z minula. Týká se to hlavně rozhraní `SelectQueryBuilder`.

### Nová rozhraní `QueryBuilder`

Zde jsou jen krátce zmíněné hlavní změny. Implementační detaily jsou uvedeny v JavaDocu rozhraní.

- `WhereQueryBuilder` a `GroupByQueryBuilder` - buildery pro dotazy s podmínkami, není vhodné je implementovat
  samostatně
  . Slouží pro účely `SelectQueryBuilder`, `UpdateQueryBuilder` a `DeleteQueryBuilder`
- Přidáno značné množství nové funkcionality do rozhraní `SelectQueryBuilder`, které je nyní
  schopno zpracovat i podmínky `WHERE`, `GROUP BY`, `HAVING`, `ORDER BY`, `LIMIT` a `OFFSET`.
- `AlterTableQueryBuilder` - builder pro příkaz `ALTER TABLE` s možností přejmenovat tabulku, smazat a přidat sloupec
- `CreateIndexQueryBuilder` - builder pro příkaz `CREATE INDEX` s možností vytvořit index pro sloupec, případně
  specifikovat. Vyhledávání podle indexovaného sloupce by poté mělo být rychlejší pro `SELECT` dotazy.
  `asc()` nebo `desc()`
- `DeleteQueryBuilder` - builder pro příkaz `DELETE` s možností přidat podmínku `WHERE`
- `UpdateQueryBuilder` - builder pro příkaz `UPDATE` s možností přidat podmínku `WHERE`

### Rozhraní `Dsl` a `Queries`

Vaším úkolem je dále rozšířit rozhraní `Queries` o nové druhy příkazů. Dále pak je vaším úkolem implementovat
statické metody v rozhraní `Dsl`, pro vytváření nových sloupců, agregátů, atd.

# První domácí úloha: SQL(ike) databáze

První úloha je tady! Vaším úkolem bude vytvořit jednoduchou databázi na ukládání dat spolu s nástrojem
na reprezentaci databázových dotazů a příkazů. Zdrojový kód z této domácí úlohy budete využívat i na druhou a třetí
úlohu,
proto doporučuji si dát na návrhu řešení záležet, aby bylo rozšiřitelné a udržitelné.

Pro úspěšné splnění úkolu je tedy třeba:

- [ ] Implementace předem připravených rozhraní včetně jejich očekávaného chování.
  **Rozhraní nijak neupravujte**.
  Detailnější popis jejich očekávaného chování naleznete v JavaDoc rozhraní. Popisy obsahují definice ekvivalence,
  jak vypadají string reprezentace atd.
- [ ] Všechny testy v aplikaci proběhnou úspěšně (**Taktéž testy nijak neupravujte**)
- [ ] Vaše implementace bude schválena po kontrole vyučujícím

## Popis Aplikace

Aplikace se skládá ze tří balíků, `data`, `query` a `execute`. Každý z těchto balíků (jak název napovídá)
má odpovědnost za jinou funkcionalitu našeho nástroje.

### Balík `data`

Balík data obsahuje interní implementaci databáze, tabulky, řádky, sloupce, datové typy a další. Tento balík
je základem celé aplikace a ostatní balíky využívají jeho implementace.
Databáze vychází z kompaktních relačních databází (typu SQLite) a obsahuje tedy jen poměrně omezenou sadu
datových typů a funkcionalit (které jsou pro účely První domácí úlohy ještě omezenější a v příštích DÚ je budeme
rozšiřovat). Dále je pak osekaná o některé pokročilé funkce, které byste mohli znát z běžných relačních databází.

#### Datové typy

Datové typy reprezentuje rozhraní `cz.fi.muni.pb162.sqlike.data.type.DataType`. Od aplikace je vyžadována kompatibilita
s těmito datovými typy:

- `INTEGER` - celé číslo
- `REAL` - desetinné číslo
- `TEXT` - textový řetězec libovolné velikosti

#### Databáze a Tabulky

Databáze je reprezentována rozhraním `cz.fi.muni.pb162.sqlike.data.database.Database`. Po vytvoření databáze
je možné vytvářet tabulky `cz.fi.muni.pb162.sqlike.data.table.Table`.

Jedná se o reprezentaci tabulky v databázi. Po vytvoření by měla obsahovat definici sloupců (tedy schema).
Během existence tabulky ji
bude možné plnit daty (řádky) `cz.fi.muni.pb162.sqlike.data.value.row.Row`.

#### Řádky a jejich hodnoty

Základní struktura tabulky je určena sloupci. Obsah je určen řádky. Každý řádek obsahuje `n` různých hodnot, kde `n`
musí odpovídat počku sloupců tabulky a hodnoty musí být kompatibilní s datovými typy sloupců tabulky.
Rozhraní `cz.fi.muni.pb162.sqlike.data.value.column.Value` reprezentuje hodnotu v tabulce.

### Balík `query`

Balík `query` je nástroj pro práci s databází, konkrétně v první domácí úloze budete implementovat:

- příkaz `CREATE TABLE` pro vytvoření tabulky
- příkaz `DROP TABLE` pro odstranění tabulky
- příkaz `INSERT INTO` pro vložení dat do tabulky
- dotaz `SELECT` pro výběr dat z tabulky (bez podmínek `WHERE`, to vás bude čekat v nadcházejících se úlohách)

Máme tedy několik druhů Query, které budeme chtít vytvářet. Metoda `cz.fi.muni.pb162.sqlike.query.Query#getQueryType`
vrátí typ dotazu, který je reprezentován tímto objektem (příklady jsou uvedeny v Javadocu rozhraní `QueryType`).

Samotné řešení vás nabádá k využití jednoho populárního design patternu (myslím, že název jednoho z balíků tomu dost
napovídá)
balík `query.result` obsahuje rozhraní zapouzdřující výsledek dotazu. Středobodem je rozhraní
`cz.fi.muni.pb162.sqlike.query.Query`,
které reprezentuje samotný dotaz, který bude možné vykonat nad databází. Balík `query.builder` obsahuje rozhraní pro
vytváření dotazů
V JavaDocu rozhraní jsou specifikovány podrobnosti o očekávaném chování metod a jejich návratových hodnotách.

### Balík `execute`

Balík execute slouží k vytváření instancí tříd, které implementujete. Obsahuje dvě rozhraní do kterých doplňte
instanciaci vámi
vytvořených tříd. Toto slouží výhradně pro účely testů

## Příklady použití

### Příkaz `CREATE TABLE`:

```java
QueryResult result = database.execute(
        Queries.createTableQuery()
                .createTable("employee")
                .column("id", "INTEGER")
                .column("name", "TEXT")
                .column("age", "INTEGER")
                .column("salary", "REAL")
                .primaryKey("id")
                .build()
);
```

### Příkaz `DROP TABLE`:

```java
QueryResult result = database.execute(
        Queries.dropTableQuery()
                .dropTable("employee")
                .build()
);
```

### Příkaz `INSERT INTO`:

```java
import cz.fi.muni.pb162.sqlike.execute.Queries;

QueryResult result = database.execute(
        Queries.insertQuery()
                .insertInto("employee", "id", "name", "age", "salary")
                .values(1, "John", 30, 1000.0)
                .values(2, "Jane", 25, 1200.0)
                .values(3, "Jack", 35, 1500.0)
                .build()
);

```

### Dotaz `SELECT`:

```java
QueryResult result = database.execute(
        Queries.selectQuery()
                .select("name", "age")
                .from("employee")
                .build()
);
```











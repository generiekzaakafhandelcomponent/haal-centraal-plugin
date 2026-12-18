# Release notes

Overzicht van wijzigingen per versie van de Haal Centraal-plugin.

## 3.0.0

Vereist Valtimo 13.58.0 of hoger. De plugin is bijgewerkt naar Spring Boot 4 en Jackson 3 en werkt daardoor niet
meer met eerdere Valtimo-versies.

## 2.2.0

Actie `hc-brp-get-bewoningen` geeft nu ook onvolledige geboortedata door: bij `geboorte.datum` van `bewoners` en `mogelijkeBewoners` komen de velden `jaar`, `maand` en `onbekend` mee (typen `JaarMaandDatum`, `JaarDatum` en `DatumOnbekend`). De plugin vult geen datum aan; de afnemer bepaalt zelf hoe een onvolledige datum wordt geïnterpreteerd. Alleen nieuwe velden, dus geen breaking change.

## 2.1.0

Nieuwe plugin **Haal Centraal BRP Personen** (BRP API Personen v2.7.0): personen raadplegen met BSN en zoeken op naam, geboortedatum, adres, nummeraanduiding of adresseerbaar object.

## 2.0.3

Haal Centraal-authenticatieplugin bijgewerkt naar versie 0.15.1.

## 2.0.2

Ondersteuning voor Valtimo 13.48.0.

## 2.0.1

Valtimo bijgewerkt naar versie 13.41.0.

## 2.0.0
Geschikt gemaakt voor Valtimo 13.0.0.

## 0.7
Eerste publieke release: BRP- en BAG-gegevens ophalen via Haal Centraal.

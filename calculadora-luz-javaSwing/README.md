# Calculadora PVPC · Luz España

Aplicación de escritorio en **Java (Swing)** que calcula el importe del **mes completo** de la factura de la luz teniendo en cuenta el calendario del PVPC.

## Cómo funciona

El usuario elige el **mes y el año**. El programa recorre todos los días y decide para cada uno:

- **Sábados, domingos y festivos nacionales de fecha fija:** todo el día es **valle**.
- **Días laborables:** se reparte el consumo a partes iguales entre los tres periodos:
  - 8 horas de **punta**.
  - 8 horas de **llano**.
  - 8 horas de **valle**.

Después multiplica los kWh de cada periodo por su precio y suma el coste de todo el mes.

## Datos que introduce el usuario

| Dato | Unidad |
|---|---|
| Mes y año | — |
| Consumo diario en días laborables | kWh/día |
| Consumo diario en fin de semana o festivo | kWh/día |
| Precio punta | €/kWh |
| Precio llano | €/kWh |
| Precio valle | €/kWh |

## Festivos nacionales considerados

Son valle todo el día:

- 1 de enero
- 6 de enero
- 1 de mayo
- 15 de agosto
- 12 de octubre
- 1 de noviembre
- 6 de diciembre
- 8 de diciembre
- 25 de diciembre

No se consideran valle los festivos autonómicos, los locales ni los nacionales de fecha movible (como Semana Santa), tal como establece la normativa del PVPC. Si caen en día laborable, se calculan como un laborable normal.

## Cálculo realizado

| Concepto | Fórmula |
|---|---|
| Consumo de cada periodo | según los días del mes y el reparto horario |
| Coste por periodo | kWh del periodo × precio del periodo |
| Coste de energía | suma de punta + llano + valle |
| Impuesto eléctrico | 5,11269632 % del coste de energía |
| Subtotal | coste de energía + impuesto eléctrico |
| IVA | 21 % del subtotal |
| **Total del mes** | **subtotal + IVA** |

También se muestra el consumo total y el **precio medio final por kWh** con impuestos incluidos.

> Se supone que el consumo se reparte de forma uniforme entre las horas de cada día. El PVPC real cambia cada hora según el mercado, por lo que el resultado es una estimación.

## Estructura del proyecto

```
calculadora-luz/
├── pom.xml
└── src/main/java/com/mycompany/calculadoraluz/
    └── CalculadoraLuz.java  → interfaz y cálculo en una sola clase
```

## Requisitos

- JDK 21
- Maven 3.8 o superior (NetBeans e IntelliJ incluyen Maven)

## Cómo ejecutarlo

Desde la carpeta del proyecto:

```bash
mvn clean package
java -jar target/calculadora-luz-1.0-SNAPSHOT.jar
```

También puedes abrir el proyecto en **NetBeans** o **IntelliJ IDEA** y pulsar **Run**.

## Ejemplo: diciembre de 2026

- Consumo diario laborable: 10 kWh.
- Consumo diario en fin de semana/festivo: 12 kWh.
- Precios: punta 0,20 €/kWh, llano 0,15 €/kWh, valle 0,10 €/kWh.

El programa detecta **21 días laborables** y **10 días valle completos** (fines de semana más el 8 y el 25 de diciembre).

| Concepto | Resultado |
|---|---|
| Consumo punta | 70,00 kWh |
| Consumo llano | 70,00 kWh |
| Consumo valle | 190,00 kWh |
| Coste punta | 14,00 € |
| Coste llano | 10,50 € |
| Coste valle | 19,00 € |
| Coste de energía | 43,50 € |
| Impuesto eléctrico | 2,22 € |
| Subtotal | 45,72 € |
| IVA (21 %) | 9,60 € |
| **Total del mes** | **55,32 €** |
| Precio medio final | 0,1676 €/kWh |

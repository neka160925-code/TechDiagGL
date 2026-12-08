package com.example.data

data class ThermalPadZoneSpec(
    val id: String,
    val componentZone: String,
    val equipmentScope: String,
    val recommendedThickness: String,
    val thicknessRange: String,
    val conductivitySpec: String,
    val hardnessHint: String,
    val workshopNotes: String
)

data class ThermalTempRangeSpec(
    val id: String,
    val componentName: String,
    val platform: String,
    val idleRange: String,
    val normalLoadRange: String,
    val cautionRange: String,
    val throttlingTemp: String,
    val normalEndFraction: Float,
    val cautionEndFraction: Float,
    val notes: String
)

object ThermalPadsAndTempsData {

    val thermalPadZones: List<ThermalPadZoneSpec> = listOf(
        ThermalPadZoneSpec(
            id = "pad_laptop_vram",
            componentZone = "Memorias VRAM (GDDR6 / GDDR6X)",
            equipmentScope = "Laptops Gamer y GPUs Dedicadas",
            recommendedThickness = "1.0 mm - 1.5 mm",
            thicknessRange = "0.5 / 1.0 / 1.25 / 1.5 mm",
            conductivitySpec = "12 - 15 W/m·K",
            hardnessHint = "Blando (Shore 00: 30-45) o Thermal Putty",
            workshopNotes = "Zona más sensible a diferencia de altura: si pones un pad demasiado grueso o duro, el disipador queda levantado sobre el die de la GPU causando throttling a 100°C."
        ),
        ThermalPadZoneSpec(
            id = "pad_vrm_mosfet",
            componentZone = "VRM MOSFETs / DrMOS de GPU y Placa",
            equipmentScope = "Laptops, Tarjetas Gráficas y Motherboards",
            recommendedThickness = "1.0 mm - 1.5 mm",
            thicknessRange = "1.0 / 1.5 mm",
            conductivitySpec = "8 - 12 W/m·K",
            hardnessHint = "Compresible (30% de compresión)",
            workshopNotes = "En laptops con placa de cobre compartida verifica si el fabricante usó Thermal Putty rosa/gris (ej. K5-Pro o Upsiren U6 Pro) en lugar de lámina cortada."
        ),
        ThermalPadZoneSpec(
            id = "pad_vrm_chokes",
            componentZone = "Bobinas / Inductores VRM (Chokes R22/1R0)",
            equipmentScope = "Tarjetas Gráficas y Laptops de Alto Consumo",
            recommendedThickness = "1.5 mm - 2.0 mm",
            thicknessRange = "1.5 / 2.0 mm",
            conductivitySpec = "6 - 10 W/m·K",
            hardnessHint = "Extra blando para no forzar soldadura",
            workshopNotes = "Las bobinas suelen ser ligeramente más bajas o altas que los MOSFETs. No comprimas en exceso o podrías generar microfisuras en sus pines."
        ),
        ThermalPadZoneSpec(
            id = "pad_nvme_ssd",
            componentZone = "SSD NVMe M.2 (Controlador + NAND)",
            equipmentScope = "Laptops y Disipadores de Motherboard PC",
            recommendedThickness = "0.5 mm - 1.0 mm",
            thicknessRange = "0.5 / 1.0 mm",
            conductivitySpec = "6 - 12 W/m·K",
            hardnessHint = "Blando · Cuidado con doblar el PCB",
            workshopNotes = "En laptops delgadas usa 0.5 mm (o lámina de grafeno/cobre delgada) si la tapa inferior presiona el SSD; 1.0 mm es estándar en escudos térmicos de PC de escritorio."
        ),
        ThermalPadZoneSpec(
            id = "pad_gpu_backplate",
            componentZone = "Backplate Trasero de GPU / VRAM Posterior",
            equipmentScope = "Tarjetas Gráficas (RTX 3080/3090/40xx)",
            recommendedThickness = "2.0 mm",
            thicknessRange = "1.5 / 2.0 / 2.5 mm",
            conductivitySpec = "8 - 12 W/m·K",
            hardnessHint = "Media-Blanda",
            workshopNotes = "Solo transfiere calor efectivo si el backplate es metálico (aluminio) y hace contacto firme sin pandear el PCB."
        ),
        ThermalPadZoneSpec(
            id = "pad_pch_laptop",
            componentZone = "PCH / Chipset Sur sin Pasta Térmica",
            equipmentScope = "Motherboards y Algunas Laptops",
            recommendedThickness = "1.0 mm",
            thicknessRange = "0.5 / 1.0 / 1.5 mm",
            conductivitySpec = "6 - 8 W/m·K",
            hardnessHint = "Blando · No usar metal líquido aquí",
            workshopNotes = "Si de fábrica trae pad entre el PCH y un heatpipe o placa metálica, nunca lo reemplaces por pasta térmica común: quedará un hueco de aire."
        )
    )

    val tempRanges: List<ThermalTempRangeSpec> = listOf(
        ThermalTempRangeSpec(
            id = "temp_laptop_cpu",
            componentName = "CPU Laptop (Intel Core / AMD Ryzen)",
            platform = "Laptop",
            idleRange = "38 - 52 °C",
            normalLoadRange = "68 - 86 °C",
            cautionRange = "87 - 94 °C",
            throttlingTemp = "95 - 105 °C (TjMax)",
            normalEndFraction = 0.62f,
            cautionEndFraction = 0.80f,
            notes = "Picos breves de 90°C en Turbo Boost pueden ser normales en laptops ultrafinas; si cae la frecuencia base por debajo de 1.5 GHz o supera 95°C sostenidos, revisar pasta seca (pump-out) o heatpipe."
        ),
        ThermalTempRangeSpec(
            id = "temp_desktop_cpu",
            componentName = "CPU PC Escritorio (Aire / Líquida AIO)",
            platform = "PC Escritorio",
            idleRange = "30 - 42 °C",
            normalLoadRange = "55 - 78 °C",
            cautionRange = "79 - 88 °C",
            throttlingTemp = "90 - 100 °C",
            normalEndFraction = 0.56f,
            cautionEndFraction = 0.78f,
            notes = "Si en reposo supera 55°C con AIO líquida, sospecha de bomba detenida, burbuja de aire o placa mal atornillada."
        ),
        ThermalTempRangeSpec(
            id = "temp_gpu_core",
            componentName = "GPU Núcleo Principal (Core)",
            platform = "Laptop / PC",
            idleRange = "32 - 48 °C",
            normalLoadRange = "62 - 80 °C",
            cautionRange = "81 - 86 °C",
            throttlingTemp = "87 - 93 °C",
            normalEndFraction = 0.60f,
            cautionEndFraction = 0.80f,
            notes = "Un salto rápido de 45°C a 87°C en 5 segundos indica falta de presión en el disipador (thermal pads muy gruesos en VRAM levantando el bloque)."
        ),
        ThermalTempRangeSpec(
            id = "temp_gpu_hotspot",
            componentName = "GPU HotSpot y VRAM GDDR6 / GDDR6X",
            platform = "Laptop / PC",
            idleRange = "40 - 55 °C",
            normalLoadRange = "72 - 92 °C",
            cautionRange = "93 - 102 °C",
            throttlingTemp = "105 - 110 °C",
            normalEndFraction = 0.64f,
            cautionEndFraction = 0.83f,
            notes = "El delta normal entre GPU Core y HotSpot es de 10°C a 15°C. Si el delta supera 25°C, hay una esquina del die sin pasta térmica."
        ),
        ThermalTempRangeSpec(
            id = "temp_nvme_ssd",
            componentName = "SSD NVMe PCIe Gen4 / Gen5",
            platform = "Laptop / PC",
            idleRange = "32 - 44 °C",
            normalLoadRange = "45 - 65 °C",
            cautionRange = "66 - 74 °C",
            throttlingTemp = "75 - 85 °C",
            normalEndFraction = 0.52f,
            cautionEndFraction = 0.76f,
            notes = "Al superar ~75°C el controlador reduce drásticamente la velocidad de escritura y puede causar congelamientos o pantallazos WHEA."
        ),
        ThermalTempRangeSpec(
            id = "temp_vrm_pch",
            componentName = "MOSFETs VRM y Chipset PCH",
            platform = "Laptop / PC",
            idleRange = "35 - 48 °C",
            normalLoadRange = "52 - 78 °C",
            cautionRange = "79 - 94 °C",
            throttlingTemp = "95 - 115 °C",
            normalEndFraction = 0.58f,
            cautionEndFraction = 0.79f,
            notes = "VRM sobre 100°C provoca caídas de FPS (Power/Thermal VRM Throttling) aunque el CPU esté frío."
        )
    )
}

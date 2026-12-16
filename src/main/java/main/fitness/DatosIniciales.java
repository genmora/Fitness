package main.fitness;

public class DatosIniciales {
    
    public static void cargarEjercicios(CatalogoEjercicios catalogo)
            throws OperacionFitnessException {

        Ejercicio ejercicio1 = new Ejercicio(
                1,
                "Sentadilla",
                "Piernas",
                "Ejercicio para fortalecer piernas y glúteos.",
                "Mantener la espalda recta, flexionar las rodillas "
                + "y bajar lentamente."
        );

        catalogo.agregarEjercicio(ejercicio1);

        catalogo.agregarEjercicio(new Ejercicio(
                2,
                "Press de banca",
                "Pecho",
                "Ejercicio para fortalecer los músculos del pecho.",
                "Acostarse en el banco, bajar la barra "
                + "de forma controlada y luego empujar hacia arriba."
        ));

        catalogo.agregarEjercicio(new Ejercicio(
                3,
                "Curl de bíceps",
                "Brazos",
                "Ejercicio para fortalecer los bíceps.",
                "Sostener las mancuernas y flexionar los codos "
                + "sin mover la parte superior de los brazos."
        ));

        catalogo.agregarEjercicio(new Ejercicio(
                4,
                "Remo con mancuerna",
                "Espalda",
                "Ejercicio para fortalecer los músculos de la espalda.",
                "Apoyar una mano sobre un banco, mantener "
                + "la espalda estable y llevar la mancuerna "
                + "hacia la cintura."
        ));

        catalogo.agregarEjercicio(new Ejercicio(
                5,
                "Plancha",
                "Core",
                "Ejercicio para fortalecer la zona abdominal.",
                "Apoyar los antebrazos y las puntas de los pies "
                + "en el suelo, manteniendo el cuerpo alineado."
        ));

        catalogo.agregarEjercicio(new Ejercicio(
                6,
                "Desplantes",
                "Piernas",
                "Ejercicio para fortalecer piernas y glúteos.",
                "Dar un paso hacia adelante y flexionar "
                + "ambas rodillas manteniendo el equilibrio."
        ));

        catalogo.agregarEjercicio(new Ejercicio(
                7,
                "Extensión de tríceps",
                "Brazos",
                "Ejercicio para fortalecer los tríceps.",
                "Extender los codos de manera controlada "
                + "manteniendo los brazos estables."
        ));

        catalogo.agregarEjercicio(new Ejercicio(
                8,
                "Peso muerto",
                "Espalda",
                "Ejercicio para fortalecer la cadena posterior.",
                "Mantener la espalda neutra, flexionar la cadera "
                + "y levantar el peso de manera controlada."
        ));
    }
}

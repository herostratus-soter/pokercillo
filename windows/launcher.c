// lanzador de windows: abre el juego con javaw usando como directorio
// de trabajo la carpeta donde esta el .exe, asi encuentra poker/imagenes,
// lib/ y puede crear datos/poker.db
#include <windows.h>

// deja en ruta solo la carpeta (corta el nombre del ejecutable)
static void recortarDirectorio(char *ruta) {
    char *posicion = ruta;
    char *ultima = NULL;
    while (*posicion != 0) {
        if (*posicion == '\\' || *posicion == '/') {
            ultima = posicion;
        }
        posicion++;
    }
    if (ultima != NULL) {
        *ultima = 0;
    }
}

int WINAPI WinMain(HINSTANCE instancia, HINSTANCE anterior, LPSTR argumentos, int mostrar) {
    (void) instancia;
    (void) anterior;
    (void) argumentos;
    (void) mostrar;

    char carpeta[MAX_PATH];
    if (GetModuleFileNameA(NULL, carpeta, MAX_PATH) == 0) {
        return 1;
    }
    recortarDirectorio(carpeta);
    SetCurrentDirectoryA(carpeta);

    // si junto al .exe hay un jre portatil se usa ese, si no el javaw del PATH
    char java[MAX_PATH];
    wsprintfA(java, "%s\\jre\\bin\\javaw.exe", carpeta);
    if (GetFileAttributesA(java) == INVALID_FILE_ATTRIBUTES) {
        lstrcpynA(java, "javaw.exe", MAX_PATH);
    }

    char comando[MAX_PATH * 3];
    wsprintfA(comando, "\"%s\" -jar \"%s\\pokercillo.jar\"", java, carpeta);

    STARTUPINFOA inicio;
    PROCESS_INFORMATION proceso;
    ZeroMemory(&inicio, sizeof(inicio));
    inicio.cb = sizeof(inicio);
    ZeroMemory(&proceso, sizeof(proceso));

    if (!CreateProcessA(NULL, comando, NULL, NULL, FALSE, 0, NULL, carpeta, &inicio, &proceso)) {
        MessageBoxA(NULL,
            "No se encontro Java. Instala Java 21 o superior y vuelve a ejecutar pokercillo.exe.",
            "Poker Destilado", MB_ICONERROR | MB_OK);
        return 1;
    }

    CloseHandle(proceso.hThread);
    CloseHandle(proceso.hProcess);
    return 0;
}

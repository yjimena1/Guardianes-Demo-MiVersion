package io.univalle.guardianes_demo;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.utils.viewport.FitViewport;

public class Main extends ApplicationAdapter {
    // =====================================================
    // TAMAÑO DEL MUNDO
    // =====================================================
    //Define de forma fija el ancho para todas las plataformas
    private static final int ANCHO_MUNDO = 1820;
    //Define de forma fija el alto para todas las plataformas
    private static final int ALTO_MUNDO = 1040;

    // =====================================================
    // OBJETOS DE DIBUJO
    // =====================================================

    //Lapiz que dibuja
    private SpriteBatch batch;
    private OrthographicCamera camera;
    private FitViewport viewport;

    // =====================================================
    // RECURSOS GRÁFICOS
    // =====================================================

    private Texture fondo;

    private Texture[] personajeWalk;
    private Texture[] personajeJump;
    private Texture[] personajeCrouch;

    private Texture[] bloques;

    private Texture personajeActual;

    // -----------------------------------------------------
    // Botones táctiles
    // -----------------------------------------------------
    private Texture btnIzquierdaActivo;
    private Texture btnIzquierdaInactivo;
    private Texture btnDerechaActivo;
    private Texture btnDerechaInactivo;
    private Texture btnArribaActivo;
    private Texture btnArribaInactivo;
    private Texture btnAbajoActivo;
    private Texture btnAbajoInactivo;

    private Rectangle rectBtnIzquierda;
    private Rectangle rectBtnDerecha;
    private Rectangle rectBtnArriba;
    private Rectangle rectBtnAbajo;

    private boolean botonIzquierdaActivo = false;
    private boolean botonDerechaActivo = false;
    private boolean botonArribaActivo = false;
    private boolean botonAbajoActivo = false;

    private boolean arribaPresionadoAnterior = false;
    private Vector3 tempCoords = new Vector3();

    // =====================================================
    // POSICIÓN Y TAMAÑO DEL PERSONAJE
    // =====================================================

    //El personaje inicia en la coordenada (150,370)
    private float posXPersonaje = 430;
    private float posYPersonaje = 150;

    //El personaje mide 50 de ancho por 70 de alto
    private float ancho = 140;
    private float altoNormal = 180;
    //tamaño del personaje al agacharse
    private float altoCrouch = 130;

    //velocidad a la que se mueve el personaje 200 frames por seg.
    private float velocidadMovimiento = 300f;

    // =====================================================
    // CONSTANTES DE FÍSICA
    // =====================================================

    private static final float GRAVEDAD = -1000f;
    private static final float VELOCIDAD_SALTO = 550f;

    // =====================================================
    // CONTROL DE SALTO
    // =====================================================

    private boolean estaSaltando = false;
    private float velocidadY = 10f;

    // =====================================================
    // CONTROL DE AGACHARSE
    // =====================================================

    private boolean estaAgachado = false;

    // =====================================================
    // CONTROL DE MOVIMIENTO
    // =====================================================

    private boolean seEstaMoviendo = false;
    private boolean mirandoDerecha = true;

    // =====================================================
    // ANIMACIÓN
    // =====================================================

    private int frameActual = 0;

    private float tiempoAnimacion = 0;
    private float tiempoEntreFrames = 0.15f;

    private int jumpFrameIndex = 0;
    private int crouchFrameIndex = 0;

    // =====================================================
    // PLATAFORMAS
    // =====================================================

    private Array<Rectangle> plataformas;
    private Array<Integer> plataformasTipo;

    // =====================================================
    // CREATE
    // =====================================================

    @Override
    public void create() {

        batch = new SpriteBatch();

        camera = new OrthographicCamera();

        viewport = new FitViewport(
            ANCHO_MUNDO,
            ALTO_MUNDO,
            camera
        );

        viewport.apply();

        camera.position.set(
            ANCHO_MUNDO / 2f,
            ALTO_MUNDO / 2f,
            0
        );

        camera.update();

        fondo = new Texture("fondoMedieval.jpg");

        // ---------------------------------------------
        // Animación caminar
        // ---------------------------------------------

        personajeWalk = new Texture[4];

        personajeWalk[0] = new Texture("characters/player/guardian/walk/caminar1.png");
        personajeWalk[1] = new Texture("characters/player/guardian/walk/caminar2.png");
        personajeWalk[2] = new Texture("characters/player/guardian/walk/caminar3.png");
        personajeWalk[3] = new Texture("characters/player/guardian/walk/caminar4.png");

        // ---------------------------------------------
        // Animación salto
        // ---------------------------------------------

        personajeJump = new Texture[3];

        personajeJump[0] = new Texture("characters/player/guardian/jump/saltar1.png");
        personajeJump[1] = new Texture("characters/player/guardian/jump/saltar2.png");
        personajeJump[2] = new Texture("characters/player/guardian/jump/saltar3.png");

        // ---------------------------------------------
        // Animación agacharse
        // ---------------------------------------------

        personajeCrouch = new Texture[3];

        personajeCrouch[0] = new Texture("characters/player/guardian/crouch/agachar1.png");
        personajeCrouch[1] = new Texture("characters/player/guardian/crouch/agachar2.png");
        personajeCrouch[2] = new Texture("characters/player/guardian/crouch/agachar3.png");

        // ---------------------------------------------
        // Texturas de bloques
        // ---------------------------------------------

        bloques = new Texture[3];

        bloques[0] = new Texture("blocks/barril.png");
        bloques[1] = new Texture("blocks/caja.png");
        bloques[2] = new Texture("blocks/pinchos.png");

        personajeActual = personajeWalk[0];

        // ---------------------------------------------
        // Inicializar botones táctiles
        // ---------------------------------------------
        btnIzquierdaActivo = new Texture("buttons/iActivo.png");
        btnIzquierdaInactivo = new Texture("buttons/Izquierda.png");
        btnDerechaActivo = new Texture("buttons/dActivo.png");
        btnDerechaInactivo = new Texture("buttons/derecha.png");
        btnArribaActivo = new Texture("buttons/AActivo.png");
        btnArribaInactivo = new Texture("buttons/arriba.png");
        btnAbajoActivo = new Texture("buttons/abActivo.png");
        btnAbajoInactivo = new Texture("buttons/abajo.png");

        // Regiones táctiles para los dedos pulgares (tamaño 160x160)
        rectBtnIzquierda = new Rectangle(80, 80, 140, 140);
        rectBtnDerecha = new Rectangle(280, 80, 140, 140);
        rectBtnAbajo = new Rectangle(1360, 80, 140, 140);
        rectBtnArriba = new Rectangle(1560, 240, 140, 140);

        inicializarPlataformas();
    }

    // =====================================================
    // CREAR PLATAFORMAS
    // =====================================================

    private void inicializarPlataformas() {

        plataformas = new Array<>();
        plataformasTipo = new Array<>();

        // Plataforma principal (suelo)

        //plataformas.add(new Rectangle(0, 400, 600, 20));
        //plataformasTipo.add(0);

        // Bloques elevados

        plataformas.add(new Rectangle(160, 125, 150, 130));
        plataformasTipo.add(0);

        plataformas.add(new Rectangle(600, 125, 150, 150));
        plataformasTipo.add(1);

        plataformas.add(new Rectangle(1000, 130, 150, 150));
        plataformasTipo.add(2);

        plataformas.add(new Rectangle(1455, 125, 150, 130));
        plataformasTipo.add(0);
    }

    // =====================================================
    // CICLO PRINCIPAL DEL JUEGO
    // =====================================================

    @Override
    public void render() {

        float deltaTime = Gdx.graphics.getDeltaTime();

        // 1. Leer teclado
        handleInput(deltaTime);

        // 2. Actualizar física
        updatePhysics(deltaTime);

        // 3. Actualizar animaciones
        updateAnimation(deltaTime);

        // 4. Dibujar pantalla
        dibujar();
    }

    // =====================================================
    // DIBUJAR
    // =====================================================


    @Override
    public void resize(int width, int height) {

        viewport.update(width, height);
    }

    private void dibujar() {

        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);

        camera.update();

        batch.setProjectionMatrix(
            camera.combined
        );

        batch.begin();

        // Fondo

        batch.draw(
            fondo,
            0,
            0,
            ANCHO_MUNDO,
            ALTO_MUNDO
        );

        // Plataformas

        for (int i = 0; i < plataformas.size; i++) {

            Rectangle plataforma = plataformas.get(i);
            int tipo = plataformasTipo.get(i);

            batch.draw(
                bloques[tipo],
                plataforma.x,
                plataforma.y,
                plataforma.width,
                plataforma.height
            );
        }

        // Personaje

        // Determinar la altura que tendrá el personaje

        float altoActual;

        if (estaAgachado) {

            // Si está agachado usamos la altura de agachado
            altoActual = altoCrouch;

        } else {

            // Si está de pie usamos la altura normal
            altoActual = altoNormal;
        }

        // Dibujar personaje con giro horizontal según hacia donde mira
        batch.draw(
            personajeActual,
            posXPersonaje,
            posYPersonaje,
            ancho,
            altoActual,
            0,
            0,
            personajeActual.getWidth(),
            personajeActual.getHeight(),
            !mirandoDerecha, // Voltear horizontalmente si NO mira a la derecha
            false            // No voltear verticalmente
        );

        // Dibujar botones táctiles en pantalla (Activo/Inactivo según la pulsación)
        batch.draw(botonIzquierdaActivo ? btnIzquierdaActivo : btnIzquierdaInactivo, rectBtnIzquierda.x, rectBtnIzquierda.y, rectBtnIzquierda.width, rectBtnIzquierda.height);
        batch.draw(botonDerechaActivo ? btnDerechaActivo : btnDerechaInactivo, rectBtnDerecha.x, rectBtnDerecha.y, rectBtnDerecha.width, rectBtnDerecha.height);
        batch.draw(botonAbajoActivo ? btnAbajoActivo : btnAbajoInactivo, rectBtnAbajo.x, rectBtnAbajo.y, rectBtnAbajo.width, rectBtnAbajo.height);
        batch.draw(botonArribaActivo ? btnArribaActivo : btnArribaInactivo, rectBtnArriba.x, rectBtnArriba.y, rectBtnArriba.width, rectBtnArriba.height);

        batch.end();
    }

    // =====================================================
    // OBTENER CAJA DE COLISIÓN (HITBOX) DEL PERSONAJE Y PLATAFORMAS
    // =====================================================

    private Rectangle getHitbox() {
        float altoActual = estaAgachado ? altoCrouch : altoNormal;
        // Hitbox ajustado para eliminar el "aire" alrededor del personaje
        float hitboxAncho = 70f;
        float hitboxOffsetX = (ancho - hitboxAncho) / 2f; // 35px a cada lado

        return new Rectangle(
            posXPersonaje + hitboxOffsetX,
            posYPersonaje,
            hitboxAncho,
            altoActual
        );
    }

    private Rectangle getPlataformaHitbox(int index) {
        Rectangle p = plataformas.get(index);
        int tipo = plataformasTipo.get(index);

        // Descuentos para eliminar el "aire" transparente de las imágenes (arriba y lados)
        float recorteArriba = 0;
        float recorteLados = 0;

        if (tipo == 0) {       // Barril
            recorteArriba = 20f;
            recorteLados = 18f;
        } else if (tipo == 1) { // Caja
            recorteArriba = 25f;
            recorteLados = 12f;
        } else if (tipo == 2) { // Pinchos
            recorteArriba = 30f;
            recorteLados = 15f;
        }

        return new Rectangle(
            p.x + recorteLados,
            p.y,
            Math.max(10f, p.width - (recorteLados * 2f)),
            Math.max(10f, p.height - recorteArriba)
        );
    }

    // =====================================================
    // ENTRADAS (TECLADO Y PANTALLA TÁCTIL)
    // =====================================================

    private void handleInput(float deltaTime) {

        seEstaMoviendo = false;
        estaAgachado = false;

        // Apagar todos los estados activos de los botones táctiles por defecto
        botonIzquierdaActivo = false;
        botonDerechaActivo = false;
        botonArribaActivo = false;
        botonAbajoActivo = false;

        // -----------------------------------------------------
        // Detección de toque táctil (Multi-touch de hasta 10 dedos)
        // -----------------------------------------------------
        for (int i = 0; i < 10; i++) {
            if (Gdx.input.isTouched(i)) {
                // Obtener coordenadas de toque en pantalla
                tempCoords.set(Gdx.input.getX(i), Gdx.input.getY(i), 0);
                // Convertir coordenadas de pantalla a coordenadas lógicas del mundo (1820x1040)
                viewport.unproject(tempCoords);

                // Comprobar si el toque está dentro de la caja de colisión (Rectangle) de cada botón
                if (rectBtnIzquierda.contains(tempCoords.x, tempCoords.y)) {
                    botonIzquierdaActivo = true;
                }
                if (rectBtnDerecha.contains(tempCoords.x, tempCoords.y)) {
                    botonDerechaActivo = true;
                }
                if (rectBtnArriba.contains(tempCoords.x, tempCoords.y)) {
                    botonArribaActivo = true;
                }
                if (rectBtnAbajo.contains(tempCoords.x, tempCoords.y)) {
                    botonAbajoActivo = true;
                }
            }
        }

        // -----------------------------------------------------
        // Combinar entradas de teclado y toques táctiles
        // -----------------------------------------------------
        boolean moverIzq = Gdx.input.isKeyPressed(Input.Keys.LEFT) || botonIzquierdaActivo;
        boolean moverDer = Gdx.input.isKeyPressed(Input.Keys.RIGHT) || botonDerechaActivo;
        boolean agacharsePresionado = Gdx.input.isKeyPressed(Input.Keys.DOWN) || botonAbajoActivo;

        // Para saltar, detectamos cuando RECIÉN se pulsa UP, o cuando RECIÉN se toca el botón Arriba
        boolean saltarJustPressed = Gdx.input.isKeyJustPressed(Input.Keys.UP) || (botonArribaActivo && !arribaPresionadoAnterior);

        // Guardamos el estado actual del botón para la siguiente iteración (evita saltos infinitos al mantener el dedo pulsado)
        arribaPresionadoAnterior = botonArribaActivo;

        // 1. Mover horizontalmente
        float dx = 0;
        if (moverIzq) {
            dx -= velocidadMovimiento * deltaTime;
            seEstaMoviendo = true;
            mirandoDerecha = false; // El personaje mira a la izquierda
        }

        if (moverDer) {
            dx += velocidadMovimiento * deltaTime;
            seEstaMoviendo = true;
            mirandoDerecha = true; // El personaje mira a la derecha
        }

        // Aplicar desplazamiento horizontal y resolver colisiones laterales con plataformas
        if (dx != 0) {
            posXPersonaje += dx;

            Rectangle jugador = getHitbox();
            float hitboxOffsetX = (ancho - jugador.width) / 2f;

            for (int i = 0; i < plataformas.size; i++) {
                Rectangle plataforma = getPlataformaHitbox(i);
                if (jugador.overlaps(plataforma)) {
                    if (dx > 0) {
                        // Moviéndose a la derecha: choca contra el lado izquierdo del objeto
                        posXPersonaje = plataforma.x - jugador.width - hitboxOffsetX;
                    } else if (dx < 0) {
                        // Moviéndose a la izquierda: choca contra el lado derecho del objeto
                        posXPersonaje = plataforma.x + plataforma.width - hitboxOffsetX;
                    }
                    jugador = getHitbox();
                }
            }
        }

        // -----------------------------------------------------
        // LÍMITES DE PANTALLA (Evitar que el personaje salga del mundo)
        // -----------------------------------------------------
        Rectangle jugadorActual = getHitbox();
        float offsetX = (ancho - jugadorActual.width) / 2f;

        if (posXPersonaje + offsetX < 0) {
            posXPersonaje = -offsetX;
        } else if (posXPersonaje + offsetX + jugadorActual.width > ANCHO_MUNDO) {
            posXPersonaje = ANCHO_MUNDO - jugadorActual.width - offsetX;
        }

        // 2. Agacharse
        if (!estaSaltando && agacharsePresionado) {
            estaAgachado = true;

            crouchFrameIndex = 1;
            tiempoAnimacion = 0;

            personajeActual = personajeCrouch[1];
        }

        // 3. Saltar
        if (saltarJustPressed && !estaSaltando) {
            estaSaltando = true;
            velocidadY = VELOCIDAD_SALTO;

            jumpFrameIndex = 0;
            tiempoAnimacion = 0;

            personajeActual = personajeJump[0];
        }

        // 4. Estado de reposo (Quieto)
        if (!seEstaMoviendo && !estaSaltando && !estaAgachado) {
            frameActual = 0;
            tiempoAnimacion = 0;

            personajeActual = personajeWalk[0];
        }
    }

    // =====================================================
    // FÍSICA Y COLISIONES
    // =====================================================

    private void updatePhysics(float deltaTime) {

        // --------------------------------------------------
        // Verificar si existe una plataforma debajo del personaje
        // --------------------------------------------------
        boolean haySueloDebajo = false;
        Rectangle jugadorHitbox = getHitbox();

        for (int i = 0; i < plataformas.size; i++) {
            Rectangle plataforma = getPlataformaHitbox(i);
            float parteSuperiorPlataforma = plataforma.y + plataforma.height;

            boolean estaDentroDelAncho = (jugadorHitbox.x + jugadorHitbox.width > plataforma.x)
                && (jugadorHitbox.x < plataforma.x + plataforma.width);

            boolean estaSobreLaPlataforma = Math.abs(posYPersonaje - parteSuperiorPlataforma) < 5;

            if (estaDentroDelAncho && estaSobreLaPlataforma) {
                haySueloDebajo = true;
                break;
            }
        }

        // Si ya no existe suelo debajo y está elevado, el personaje comienza a caer
        if (posYPersonaje > 140 && !haySueloDebajo && !estaSaltando) {
            estaSaltando = true;
            velocidadY = 0;
        }

        // Si no está saltando ni cayendo, finaliza la física vertical
        if (!estaSaltando) {
            return;
        }

        // --------------------------------------------------
        // Movimiento vertical
        // --------------------------------------------------
        float posicionAnteriorY = posYPersonaje;

        velocidadY += GRAVEDAD * deltaTime;
        posYPersonaje += velocidadY * deltaTime;

        Rectangle jugador = getHitbox();

        // --------------------------------------------------
        // Verificar colisiones verticales con plataformas
        // --------------------------------------------------
        for (int i = 0; i < plataformas.size; i++) {
            Rectangle plataforma = getPlataformaHitbox(i);
            float parteSuperiorPlataforma = plataforma.y + plataforma.height;

            boolean coincideEnX = (jugador.x + jugador.width > plataforma.x)
                && (jugador.x < plataforma.x + plataforma.width);

            if (coincideEnX) {
                // Aterrizar sobre una plataforma (cayendo)
                if (velocidadY <= 0) {
                    boolean estabaArriba = posicionAnteriorY >= parteSuperiorPlataforma - 5;
                    boolean ahoraEstaAbajo = posYPersonaje <= parteSuperiorPlataforma;

                    if (estabaArriba && ahoraEstaAbajo) {
                        posYPersonaje = parteSuperiorPlataforma;
                        velocidadY = 0;
                        estaSaltando = false;

                        jumpFrameIndex = 0;
                        tiempoAnimacion = 0;
                        personajeActual = personajeWalk[0];
                        break;
                    }
                }
                // Colisión con la parte inferior de una plataforma (subiendo)
                else if (velocidadY > 0) {
                    float parteInferiorPlataforma = plataforma.y;
                    boolean estabaAbajo = posicionAnteriorY + jugador.height <= parteInferiorPlataforma + 10;
                    boolean ahoraSuperaInferior = posYPersonaje + jugador.height >= parteInferiorPlataforma;

                    if (estabaAbajo && ahoraSuperaInferior) {
                        posYPersonaje = parteInferiorPlataforma - jugador.height;
                        velocidadY = 0; // Detener el salto hacia arriba
                        break;
                    }
                }
            }
        }

        // --------------------------------------------------
        // Evitar que caiga fuera del suelo del mundo (y = 140)
        // --------------------------------------------------
        if (posYPersonaje < 140) {
            posYPersonaje = 140;
            velocidadY = 0;
            estaSaltando = false;
            personajeActual = personajeWalk[0];
        }
    }

    // =====================================================
    // ANIMACIONES
    // =====================================================

    private void updateAnimation(float deltaTime) {

        if (estaSaltando) {

            tiempoAnimacion += deltaTime;

            if (tiempoAnimacion >= tiempoEntreFrames) {

                tiempoAnimacion = 0;

                if (jumpFrameIndex < personajeJump.length - 1) {
                    jumpFrameIndex++;
                }

                personajeActual = personajeJump[jumpFrameIndex];
            }

        } else if (estaAgachado) {

            tiempoAnimacion += deltaTime;

            if (tiempoAnimacion >= tiempoEntreFrames * 2) {

                tiempoAnimacion = 0;

                crouchFrameIndex =
                    (crouchFrameIndex + 1)
                        % personajeCrouch.length;

                personajeActual =
                    personajeCrouch[crouchFrameIndex];
            }

        } else if (seEstaMoviendo) {

            tiempoAnimacion += deltaTime;

            if (tiempoAnimacion >= tiempoEntreFrames) {

                tiempoAnimacion = 0;

                frameActual =
                    (frameActual + 1)
                        % personajeWalk.length;

                personajeActual =
                    personajeWalk[frameActual];
            }
        }
    }

    // =====================================================
    // LIBERAR MEMORIA
    // =====================================================

    @Override
    public void dispose() {

        batch.dispose();
        fondo.dispose();

        for (Texture texture : personajeWalk) {
            texture.dispose();
        }

        for (Texture texture : personajeJump) {
            texture.dispose();
        }

        for (Texture texture : personajeCrouch) {
            texture.dispose();
        }

        for (Texture texture : bloques) {
            texture.dispose();
        }

        // Liberar texturas de los botones táctiles
        if (btnIzquierdaActivo != null) btnIzquierdaActivo.dispose();
        if (btnIzquierdaInactivo != null) btnIzquierdaInactivo.dispose();
        if (btnDerechaActivo != null) btnDerechaActivo.dispose();
        if (btnDerechaInactivo != null) btnDerechaInactivo.dispose();
        if (btnArribaActivo != null) btnArribaActivo.dispose();
        if (btnArribaInactivo != null) btnArribaInactivo.dispose();
        if (btnAbajoActivo != null) btnAbajoActivo.dispose();
        if (btnAbajoInactivo != null) btnAbajoInactivo.dispose();
    }
}

package com.upao.gameitems.blockchain;

import com.upao.gameitems.exception.BlockchainException;
import java.io.IOException;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.web3j.abi.FunctionEncoder;
import org.web3j.abi.FunctionReturnDecoder;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.Address;
import org.web3j.abi.datatypes.DynamicArray;
import org.web3j.abi.datatypes.DynamicStruct;
import org.web3j.abi.datatypes.Function;
import org.web3j.abi.datatypes.Type;
import org.web3j.abi.datatypes.Utf8String;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.request.Transaction;
import org.web3j.protocol.core.methods.response.EthCall;
import org.web3j.protocol.core.methods.response.EthEstimateGas;
import org.web3j.protocol.core.methods.response.EthSendTransaction;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.tx.RawTransactionManager;
import org.web3j.tx.response.PollingTransactionReceiptProcessor;
import org.web3j.tx.response.TransactionReceiptProcessor;

@Component
public class Web3jGameItemsGateway implements GameItemsGateway {

    private static final long INTERVALO_RECIBO_MS = 500;
    private static final int INTENTOS_RECIBO = 60;
    private static final int PORCENTAJE_MARGEN_GAS = 120;
    private static final int CIEN = 100;

    private final Web3j web3j;
    private final DespliegueContratos despliegue;
    private final String direccionCuentaJuego;
    private final RawTransactionManager gestorTransacciones;
    private final TransactionReceiptProcessor procesadorRecibos;
    private volatile Long nivelMaximoEnCache;

    public Web3jGameItemsGateway(Web3j web3j, Credentials cuentaJuego, DespliegueContratos despliegue) {
        this.web3j = web3j;
        this.despliegue = despliegue;
        this.direccionCuentaJuego = cuentaJuego.getAddress();
        this.gestorTransacciones = new RawTransactionManager(web3j, cuentaJuego, despliegue.chainId());
        this.procesadorRecibos = new PollingTransactionReceiptProcessor(web3j, INTERVALO_RECIBO_MS, INTENTOS_RECIBO);
    }

    @Override
    public List<ItemOnChain> itemsDe(String wallet) {
        Function funcion = funcion("verItemsDe", List.of(new Address(wallet)),
                new TypeReference<DynamicArray<EstructuraItem>>() { });
        DynamicArray<?> lista = (DynamicArray<?>) consultar(despliegue.gameItems(), funcion).get(0);
        List<ItemOnChain> items = new ArrayList<>();
        for (Object elemento : lista.getValue()) {
            items.add(((EstructuraItem) elemento).aItem());
        }
        return items;
    }

    @Override
    public Optional<ItemOnChain> item(long idItem) {
        if (idItem < 1 || idItem > totalCreados()) {
            return Optional.empty();
        }
        Function funcion = funcion("verItem", List.of(new Uint256(idItem)), new TypeReference<EstructuraItem>() { });
        return Optional.of(((EstructuraItem) consultar(despliegue.gameItems(), funcion).get(0)).aItem());
    }

    @Override
    public String propietarioDe(long idItem) {
        Function funcion = funcion("ownerOf", List.of(new Uint256(idItem)), new TypeReference<Address>() { });
        return ((Address) consultar(despliegue.gameItems(), funcion).get(0)).getValue();
    }

    @Override
    public long nivelMaximo() {
        if (nivelMaximoEnCache == null) {
            Function funcion = funcion("NIVEL_MAXIMO", List.of(), new TypeReference<Uint256>() { });
            nivelMaximoEnCache = numero(consultar(despliegue.gameItems(), funcion).get(0));
        }
        return nivelMaximoEnCache;
    }

    @Override
    public synchronized String subirNivel(long idItem, long nuevoNivel) {
        Function funcion = funcion("subirNivel", List.of(new Uint256(idItem), new Uint256(nuevoNivel)));
        String datos = FunctionEncoder.encode(funcion);
        try {
            BigInteger limiteGas = estimarGas(datos);
            BigInteger precioGas = web3j.ethGasPrice().send().getGasPrice();
            EthSendTransaction envio = gestorTransacciones.sendTransaction(
                    precioGas, limiteGas, despliegue.gameItems(), datos, BigInteger.ZERO);
            if (envio.hasError()) {
                throw new BlockchainException("No se pudo enviar la transaccion: " + envio.getError().getMessage());
            }
            TransactionReceipt recibo = procesadorRecibos.waitForTransactionReceipt(envio.getTransactionHash());
            if (!recibo.isStatusOK()) {
                throw new BlockchainException("La transaccion fue rechazada por el contrato");
            }
            return recibo.getTransactionHash();
        } catch (IOException | org.web3j.protocol.exceptions.TransactionException e) {
            throw new BlockchainException("No se pudo completar la transaccion en la blockchain", e);
        }
    }

    @Override
    public ElegibilidadArena elegibilidadArena(String wallet, long idItem) {
        Function motivo = funcion("motivoRechazo", List.of(new Address(wallet), new Uint256(idItem)),
                new TypeReference<Utf8String>() { });
        String texto = ((Utf8String) consultar(despliegue.arenaExterna(), motivo).get(0)).getValue();
        Function nivelMinimo = funcion("NIVEL_MINIMO", List.of(), new TypeReference<Uint256>() { });
        long minimo = numero(consultar(despliegue.arenaExterna(), nivelMinimo).get(0));
        return new ElegibilidadArena(texto.isEmpty(), texto, minimo);
    }

    private long totalCreados() {
        Function funcion = funcion("totalCreados", List.of(), new TypeReference<Uint256>() { });
        return numero(consultar(despliegue.gameItems(), funcion).get(0));
    }

    private BigInteger estimarGas(String datos) throws IOException {
        EthEstimateGas estimacion = web3j.ethEstimateGas(
                Transaction.createEthCallTransaction(direccionCuentaJuego, despliegue.gameItems(), datos)).send();
        if (estimacion.hasError()) {
            throw new BlockchainException("El contrato rechazo la operacion: " + estimacion.getError().getMessage());
        }
        return estimacion.getAmountUsed().multiply(BigInteger.valueOf(PORCENTAJE_MARGEN_GAS))
                .divide(BigInteger.valueOf(CIEN));
    }

    private List<Type> consultar(String contrato, Function funcion) {
        try {
            EthCall respuesta = web3j.ethCall(
                    Transaction.createEthCallTransaction(null, contrato, FunctionEncoder.encode(funcion)),
                    DefaultBlockParameterName.LATEST).send();
            if (respuesta.hasError()) {
                throw new BlockchainException("La consulta al contrato fallo: " + respuesta.getError().getMessage());
            }
            return FunctionReturnDecoder.decode(respuesta.getValue(), funcion.getOutputParameters());
        } catch (IOException e) {
            throw new BlockchainException("No se pudo conectar con el nodo de la blockchain", e);
        }
    }

    private static Function funcion(String nombre, List<Type> entradas, TypeReference<?>... salidas) {
        return new Function(nombre, entradas, List.of(salidas));
    }

    private static long numero(Type valor) {
        return ((Uint256) valor).getValue().longValueExact();
    }

    public static class EstructuraItem extends DynamicStruct {

        public EstructuraItem(Uint256 id, Utf8String nombre, Utf8String tipo, Uint256 rareza, Uint256 nivel) {
            super(id, nombre, tipo, rareza, nivel);
        }

        ItemOnChain aItem() {
            List<Type> campos = getValue();
            return new ItemOnChain(
                    numero(campos.get(0)),
                    ((Utf8String) campos.get(1)).getValue(),
                    ((Utf8String) campos.get(2)).getValue(),
                    numero(campos.get(3)),
                    numero(campos.get(4)));
        }
    }
}

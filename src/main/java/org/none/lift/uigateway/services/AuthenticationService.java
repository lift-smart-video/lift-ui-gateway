// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.services;

import org.none.lift.uigateway.dtos.AuthenticationRequest;
import org.none.lift.uigateway.dtos.AuthenticationResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthenticationService {
//    private final PasswordEncoder passwordEncoder;
    //    private final JwtService jwtService;
//    private final AuthenticationManager authenticationManager;

    //    private final TTransport tTransport;
//    private final TProtocol tProtocol;
//    private final ProducerTemplate producerTemplate;

    public AuthenticationResponse authenticate(AuthenticationRequest request) {

        return new AuthenticationResponse("ASDasd", "asdasd", 4600);
    }

    public void refreshToken(HttpServletRequest request, HttpServletResponse response) {
    }

    public void sendToClient() {
//        try {
//            TTransport transport = tTransport;
//            String[] args = {"simple"};
//
//            if (!tTransport.isOpen()) {
//                if (args[0].contains("simple")) {
//                    transport = new TSocket("localhost", 8000);
//                    transport.open();
//                } else {
//                    /*
//                     * Similar to the server, you can use the parameters to setup client parameters or
//                     * use the default settings. On the client side, you will need a TrustStore which
//                     * contains the trusted certificate along with the public key.
//                     * For this example it's a self-signed cert.
//                     */
//                    TSSLTransportFactory.TSSLTransportParameters params = new TSSLTransportFactory.TSSLTransportParameters();
//                    params.setTrustStore("../../lib/java/test/resources/.truststore", "thrift", "SunX509", "JKS");
//                    /*
//                     * Get a client transport instead of a server transport. The connection is opened on
//                     * invocation of the factory method, no need to specifically call open()
//                     */
//                    transport = TSSLTransportFactory.getClientSocket("localhost", 9091, 0, params);
//                }
//            }
//            TProtocol protocol = tProtocol;
//            if (protocol == null) {
//                protocol = new TBinaryProtocol(transport);
//            }
//            Calculator.Client client = new Calculator.Client(protocol);
//            perform(client);
//            transport.close();
//        } catch (TException x) {
//            x.printStackTrace();
//        }
    }

//    private static void perform(Calculator.Client client) throws TException {
//        client.ping();
//        System.out.println("ping()");
//
//        int sum = client.add(1, 1);
//        System.out.println("1+1=" + sum);
//
//        Work work = new Work();
//
//        work.op = Operation.DIVIDE;
//        work.num1 = 1;
//        work.num2 = 0;
//        try {
//            int quotient = client.calculate(1, work);
//            System.out.println("Whoa we can divide by 0");
//        } catch (InvalidOperation io) {
//            System.out.println("Invalid operation: " + io.why);
//        }
//
//        work.op = Operation.SUBTRACT;
//        work.num1 = 15;
//        work.num2 = 10;
//        try {
//            int diff = client.calculate(1, work);
//            System.out.println("15-10=" + diff);
//        } catch (InvalidOperation io) {
//            System.out.println("Invalid operation: " + io.why);
//        }
//
//        SharedStruct log = client.getStruct(1);
//        System.out.println("Check log: " + log.value);
//    }
}

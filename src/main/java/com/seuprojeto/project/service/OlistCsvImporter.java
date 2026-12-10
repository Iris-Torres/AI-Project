package com.seuprojeto.project.service;

import com.opencsv.CSVReader;
import com.seuprojeto.project.model.Customer;
import com.seuprojeto.project.model.Order;
import com.seuprojeto.project.model.OrderPayment;
import com.seuprojeto.project.repository.CustomerRepository;
import com.seuprojeto.project.repository.OrderPaymentRepository;
import com.seuprojeto.project.repository.OrderRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Component
public class OlistCsvImporter implements CommandLineRunner {

    private final CustomerRepository customerRepo;
    private final OrderRepository orderRepo;
    private final OrderPaymentRepository paymentRepo;

    public OlistCsvImporter(CustomerRepository customerRepo, OrderRepository orderRepo, OrderPaymentRepository paymentRepo) {
        this.customerRepo = customerRepo;
        this.orderRepo = orderRepo;
        this.paymentRepo = paymentRepo;
    }

    @Override
    public void run(String... args) throws Exception {
        if (customerRepo.count() > 0) {
            System.out.println("Base de dados Olist já carregada!");
            return;
        }

        System.out.println("A importar ficheiros CSV da Olist...");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        // 1. Importar Clientes
        Map<String, Customer> customerMap = new HashMap<>();
        try (CSVReader reader = new CSVReader(new InputStreamReader(
                new ClassPathResource("data/olist_customers_dataset.csv").getInputStream(), StandardCharsets.UTF_8))) {
            reader.readNext(); // ignorar cabeçalho
            String[] col;
            while ((col = reader.readNext()) != null) {
                Customer c = new Customer();
                c.setCustomerId(col[0]);
                c.setCustomerUniqueId(col[1]);
                c.setCustomerZipCodePrefix(col[2]);
                c.setCustomerCity(col[3]);
                c.setCustomerState(col[4]);
                customerMap.put(col[0], c);
            }
        }
        customerRepo.saveAll(customerMap.values());

        // 2. Importar Pedidos (ligando ao Cliente)
        Map<String, Order> orderMap = new HashMap<>();
        try (CSVReader reader = new CSVReader(new InputStreamReader(
                new ClassPathResource("data/olist_orders_dataset.csv").getInputStream(), StandardCharsets.UTF_8))) {
            reader.readNext();
            String[] col;
            while ((col = reader.readNext()) != null) {
                Order o = new Order();
                o.setOrderId(col[0]);
                o.setCustomer(customerMap.get(col[1]));
                o.setOrderStatus(col[2]);
                if (!col[3].isEmpty()) {
                    o.setOrderPurchaseTimestamp(LocalDateTime.parse(col[3], formatter));
                }
                orderMap.put(col[0], o);
            }
        }
        orderRepo.saveAll(orderMap.values());

        // 3. Importar Pagamentos (ligando ao Pedido)
        List<OrderPayment> payments = new ArrayList<>();
        try (CSVReader reader = new CSVReader(new InputStreamReader(
                new ClassPathResource("data/olist_order_payments_dataset.csv").getInputStream(), StandardCharsets.UTF_8))) {
            reader.readNext();
            String[] col;
            while ((col = reader.readNext()) != null) {
                OrderPayment p = new OrderPayment();
                p.setOrder(orderMap.get(col[0]));
                p.setPaymentSequential(Integer.parseInt(col[1]));
                p.setPaymentType(col[2]);
                p.setPaymentInstallments(Integer.parseInt(col[3]));
                p.setPaymentValue(Double.parseDouble(col[4]));
                payments.add(p);
            }
        }
        paymentRepo.saveAll(payments);

        System.out.println("Importação concluída com sucesso!");
    }
}
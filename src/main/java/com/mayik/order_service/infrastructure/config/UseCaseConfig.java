package com.mayik.order_service.infrastructure.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mayik.order_service.application.port.in.OrderServiceUseCase;
import com.mayik.order_service.application.port.out.OutboxPort;
import com.mayik.order_service.application.port.out.ProductValidatorPort;
import com.mayik.order_service.application.port.out.TxRunner;
import com.mayik.order_service.application.usecase.OrderService;
import com.mayik.order_service.domain.repository.OrderRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.function.Supplier;

@Configuration
public class UseCaseConfig {

  @Bean
  public OrderServiceUseCase orderServiceUseCase(
          OrderRepository orderRepository,
          ProductValidatorPort productValidatorPort,
          OutboxPort outboxPort,
          TxRunner txRunner
  ) {
    return new OrderService(orderRepository, productValidatorPort, outboxPort, txRunner);
  }

  @Bean
  public ObjectMapper objectMapper() {
    ObjectMapper mapper = new ObjectMapper();
    mapper.findAndRegisterModules();
    return mapper;
  }



  @Bean
  public TxRunner txRunner(PlatformTransactionManager transactionManager) {
    TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
    return new TxRunner() {
      @Override
      public <T> T inTransaction(Supplier<T> action) {
        return transactionTemplate.execute(status -> action.get());
      }
    };
  }

  @Bean
  public OrderService orderService(
      OrderRepository orderRepository,
      ProductValidatorPort productValidatorPort,
      OutboxPort outboxPort,
      TxRunner txRunner) {
    return new OrderService(orderRepository, productValidatorPort, outboxPort, txRunner);
  }
}

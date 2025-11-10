package br.com.foursales.foursale_api.report;

import br.com.foursales.foursale_api.report.models.AverageOrderValueProjection;
import br.com.foursales.foursale_api.report.models.FinancialSummaryProjection;
import br.com.foursales.foursale_api.report.models.TopFiveSpendersProjection;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
@SuppressWarnings("unchecked")
public class ReportRepository {

    private final EntityManager entityManager;

    public List<TopFiveSpendersProjection> searchTopFiveSpenders() {
        final String SQL =
            """
            select u.username,
                   u.name,
                   count(distinct op.product_id) as orders,
                   sum(op.quantity) as products,
                   sum(op.quantity * op.price) as total
              from order_product op
             inner join `order` o
                on o.id = op.order_id
               and o.status = 'FINISHED'
               and o.type = 'OUTBOUND'
             inner join `user` u
                on u.id = o.user_id
             group by u.username, u.name
             order by total desc
             limit 5
            """;

        List<Object[]> results = entityManager.createNativeQuery(SQL).getResultList();
        return results.stream()
            .map(row ->
                TopFiveSpendersProjection.builder()
                    .username((String) row[0])
                    .name((String) row[1])
                    .orders(((Number) row[2]).longValue())
                    .products(((Number) row[3]).longValue())
                    .total((BigDecimal) row[4])
                .build()
            ).collect(Collectors.toList());
    }

    public FinancialSummaryProjection searchFinancialSummary() {
        final String SQL =
            """
            with
            
            cte_total as (
                SELECT sum(
                           case
                               when o.type = 'OUTBOUND' then op.quantity * op.price
                               else 0
                           end
                       ) as total_outbound,
                       sum(
                           case
                               when o.type = 'INBOUND' then op.quantity * op.price
                               else 0
                           end
                       ) as total_inbound
                  from `order` o
                 inner join order_product op
                    on op.order_id = o.id
                 where o.status = 'FINISHED'
            )
            
            select total_outbound,
                   total_inbound,
                   (total_inbound - total_outbound) as profit
              from cte_total;
            """;

        List<Object[]> results = entityManager.createNativeQuery(SQL).getResultList();
        return results.stream()
            .map(row ->
                FinancialSummaryProjection.builder()
                    .totalOutbound((BigDecimal) row[0])
                    .totalInbound((BigDecimal) row[1])
                    .profit((BigDecimal) row[2])
                .build()
            ).findFirst()
            .orElse(null);
    }

    public List<AverageOrderValueProjection> searchAverageOrderValuePerUser() {
        final String SQL =
            """
            SELECT u.username,
                   u.name,
                   AVG(op.quantity * op.price) as average_order_value
              from `order` o
             inner join `user` u
                on u.id = o.user_id
             inner join order_product op
                on op.order_id = o.id
             where o.status = 'FINISHED'
               and o.type = 'OUTBOUND'
             group by u.username, u.name
            """;

        List<Object[]> results = entityManager.createNativeQuery(SQL).getResultList();
        return results.stream()
            .map(row ->
                AverageOrderValueProjection.builder()
                    .username((String) row[0])
                    .name((String) row[1])
                    .averageOrderValue((BigDecimal) row[2])
                .build()
            ).collect(Collectors.toList());
    }

}

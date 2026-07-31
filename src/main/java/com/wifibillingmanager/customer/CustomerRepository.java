package com.wifibillingmanager.customer;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

public interface CustomerRepository extends MongoRepository<Customer, String> {

    Optional<Customer> findByCustomerId(String customerId);

    Optional<Customer> findByConnectionId(String connectionId);

    boolean existsByConnectionId(String connectionId);

    boolean existsByCustomerId(String customerId);

    @Query("""
            {
              '$or': [
                { 'name': { '$regex': ?0, '$options': 'i' } },
                { 'phoneNumber': { '$regex': ?0, '$options': 'i' } },
                { 'customerId': { '$regex': ?0, '$options': 'i' } },
                { 'connectionId': { '$regex': ?0, '$options': 'i' } }
              ]
            }
            """)
    List<Customer> searchCustomers(String query);

    List<Customer> findByNameContainingIgnoreCaseOrPhoneNumberContainingOrConnectionIdContainingIgnoreCase(
            String name,
            String phoneNumber,
            String connectionId
    );
}

package vn.rikkei.cinemabox.customer;

import org.springframework.stereotype.Service;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public CustomerResponse createCustomer(CustomerRequest request){
        if (customerRepository.existsByEmail(request.getEmail())){
            throw new IllegalArgumentException("Email người dùng đã tồn tại, vui lòng kiểm tra lại");
        }
        Customer customer = customerRepository.save(new Customer(
                null,
                request.getFullName(),
                request.getEmail(),
                request.getPhone(),
                request.getMemberLevel(),
                 null
        ));
        return new CustomerResponse(
                customer.getId(),
                customer.getFullName(),
                customer.getEmail(),
                customer.getPhone(),
                customer.getMemberLevel(),
                customer.getCreatedAt()
        );
    }
}

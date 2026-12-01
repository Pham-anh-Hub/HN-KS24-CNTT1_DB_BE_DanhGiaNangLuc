package vn.rikkei.cinemabox.customer;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import vn.rikkei.cinemabox.common.PageResponse;
import vn.rikkei.cinemabox.common.ResourceNotFoundException;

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


    public CustomerResponse getCustomerById(Long id){
        Customer target = customerRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Khách hàng không tồn tại, vui lòng kiểm tra lại"));
        return new CustomerResponse(
                target.getId(),
                target.getFullName(),
                target.getEmail(),
                target.getPhone(),
                target.getMemberLevel(),
                target.getCreatedAt()
        );
    }

    public PageResponse<CustomerResponse> getCustomers(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<CustomerResponse> result = customerRepository.findAll(pageable)
                .map((c) -> new CustomerResponse(
                        c.getId(),
                        c.getFullName(),
                        c.getEmail(),
                        c.getPhone(),
                        c.getMemberLevel(),
                        c.getCreatedAt()
                ));
        return PageResponse.from(result);
    }
}

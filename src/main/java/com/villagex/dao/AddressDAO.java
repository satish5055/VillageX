package com.villagex.dao;

import com.villagex.model.Address;
import com.villagex.util.HibernateUtil;
import org.hibernate.Session;
import java.util.List;

/**
 * Data access object for customer delivery addresses.
 */
public class AddressDAO {

    public List<Address> findByCustomerId(Long customerId) {
        if (customerId == null) {
            return List.of();
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "from Address a where a.customer.userId = :cid order by a.defaultAddress desc, a.addressId desc",
                    Address.class
            ).setParameter("cid", customerId).list();
        }
    }

    public Address findById(Long addressId) {
        if (addressId == null) {
            return null;
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "select a from Address a join fetch a.customer where a.addressId = :id",
                    Address.class
            ).setParameter("id", addressId).uniqueResult();
        }
    }

    public Address save(Address address) {
        return HibernateUtil.inTransaction(session -> {
            if (address.isDefaultAddress()) {
                session.createMutationQuery(
                        "update Address a set a.defaultAddress = false where a.customer.userId = :cid"
                ).setParameter("cid", address.getCustomer().getUserId()).executeUpdate();
            }
            if (address.getAddressId() == null) {
                session.persist(address);
                return address;
            }
            return session.merge(address);
        });
    }

    public void delete(Long customerId, Long addressId) {
        HibernateUtil.inTransactionVoid(session -> {
            Address addr = session.get(Address.class, addressId);
            if (addr != null && addr.getCustomer().getUserId().equals(customerId)) {
                session.remove(addr);
            }
        });
    }
}

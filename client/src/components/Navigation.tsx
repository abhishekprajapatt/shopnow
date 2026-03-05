import React, { useState } from 'react';
import { FiMenu, FiX } from 'react-icons/fi';

interface NavigationProps {
  currentPage: string;
  onNavigate: (pageId: string) => void;
}

const Navigation: React.FC<NavigationProps> = ({ currentPage, onNavigate }) => {
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  const toggleMenu = () => {
    setMobileMenuOpen(!mobileMenuOpen);
  };

  const navItems = [
    { id: 'dashboard', label: 'Dashboard' },
    { id: 'users', label: 'Users' },
    { id: 'orders', label: 'Orders' },
    { id: 'shipments', label: 'Shipments' },
    { id: 'tracking', label: 'Track' },
  ];

  return (
    <nav className="bg-gradient-to-r from-blue-600 to-blue-700 text-white shadow-lg sticky top-0 z-50">
      <div className="max-w-6xl mx-auto px-5 py-4 flex justify-between items-center">
        <div className="text-2xl font-bold">ShopNow</div>

        <button className="md:hidden text-2xl" onClick={toggleMenu}>
          {mobileMenuOpen ? <FiX /> : <FiMenu />}
        </button>

        <ul
          className={`${mobileMenuOpen ? 'flex' : 'hidden'} md:flex flex-col md:flex-row gap-0 absolute md:relative top-16 md:top-auto left-0 right-0 md:left-auto md:right-auto bg-blue-700 md:bg-transparent w-full md:w-auto`}
        >
          {navItems.map((item) => (
            <li key={item.id}>
              <button
                className={`w-full md:w-auto px-5 py-3 text-left md:text-center border-b-2 md:border-b-4 hover:bg-blue-500 md:hover:bg-transparent transition ${
                  currentPage === item.id
                    ? 'border-yellow-300 bg-blue-600'
                    : 'border-transparent'
                }`}
                onClick={() => {
                  onNavigate(item.id);
                  setMobileMenuOpen(false);
                }}
              >
                {item.label}
              </button>
            </li>
          ))}
        </ul>
      </div>
    </nav>
  );
};

export default Navigation;

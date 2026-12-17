import React from 'react';
import Header from './Header';
import '../../styles/Dashboard.css';

const DashboardLayout = ({ children, contentClassName = '' }) => {
    return (
        <div className="dashboard-layout">
            <Header />
            <main className={`main-content ${contentClassName}`}>
                {children}
            </main>
        </div>
    );
};

export default DashboardLayout;

import Header from './Header';
import React from 'react';

export default function Layout({ children }:{ children: React.ReactNode }){
  return (
    <div className="min-h-full">
      <Header/>
      <main className="mx-auto max-w-5xl px-4 py-8">
        {children}
      </main>
    </div>
  );
}



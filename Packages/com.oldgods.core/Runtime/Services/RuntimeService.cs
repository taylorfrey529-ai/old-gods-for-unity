using System;
using System.Collections.Generic;

namespace OldGods.Core
{
    public interface IRuntimeService
    {
        string Name { get; }
        bool Initialized { get; }
        void Initialize();
        void Shutdown();
    }

    public abstract class RuntimeService : IRuntimeService
    {
        public abstract string Name { get; }
        public bool Initialized { get; private set; }

        public void Initialize()
        {
            if (Initialized)
                return;

            OnInitialize();
            Initialized = true;
        }

        public void Shutdown()
        {
            if (!Initialized)
                return;

            OnShutdown();
            Initialized = false;
        }

        protected abstract void OnInitialize();
        protected abstract void OnShutdown();
    }

    public sealed class ServiceRegistry
    {
        private readonly Dictionary<Type, IRuntimeService> services = new Dictionary<Type, IRuntimeService>();
        private readonly List<IRuntimeService> order = new List<IRuntimeService>();

        public int Count => order.Count;

        public void Register<T>(T service) where T : class, IRuntimeService
        {
            if (service == null)
                throw new ArgumentNullException(nameof(service));

            Type key = typeof(T);
            if (services.ContainsKey(key))
                throw new InvalidOperationException($"Service '{key.Name}' is already registered.");

            services.Add(key, service);
            order.Add(service);
        }

        public T Resolve<T>() where T : class, IRuntimeService
        {
            if (!services.TryGetValue(typeof(T), out IRuntimeService service))
                throw new KeyNotFoundException($"Service '{typeof(T).Name}' is not registered.");
            return (T)service;
        }

        public bool TryResolve<T>(out T service) where T : class, IRuntimeService
        {
            if (services.TryGetValue(typeof(T), out IRuntimeService found))
            {
                service = (T)found;
                return true;
            }

            service = null;
            return false;
        }

        public void InitializeAll()
        {
            for (int i = 0; i < order.Count; i++)
                order[i].Initialize();
        }

        public void ShutdownAll()
        {
            for (int i = order.Count - 1; i >= 0; i--)
                order[i].Shutdown();
        }
    }
}
